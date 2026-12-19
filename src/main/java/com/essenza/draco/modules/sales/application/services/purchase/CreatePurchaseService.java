package com.essenza.draco.modules.sales.application.services.purchase;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.CreateFullOrderDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.dto.order.SaveOrderDetailsDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.CreatePurchaseRequest;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseDetailDto;
import com.essenza.draco.modules.sales.application.input.purchase.CreatePurchaseUseCase;
import com.essenza.draco.modules.sales.application.output.repository.PurchaseLedger.NewPurchase;
import com.essenza.draco.modules.sales.application.output.repository.PurchaseLedger.PurchaseRow;
import com.essenza.draco.modules.sales.domain.model.order.DeliveryMethod;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.purchase.CartSplit;
import com.essenza.draco.modules.sales.domain.model.purchase.CartSplit.Group;
import com.essenza.draco.modules.sales.domain.model.purchase.CartSplit.Item;
import com.essenza.draco.shared.common.marketplace.OfferStock;
import com.essenza.draco.shared.common.marketplace.OfferStock.OfferQuote;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class CreatePurchaseService implements CreatePurchaseUseCase {

    private final PurchaseSupport support;

    public CreatePurchaseService(PurchaseSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public PurchaseDetailDto create(CreatePurchaseRequest input) {
        RequestActor actor = support.actors.current().require(PurchaseSupport.SALES_MANAGE);
        long company = actor.companyId();
        SaveOrderDetailsDto details = input.details();

        Map<Long, BigDecimal> ownDiscounts = new HashMap<>();
        for (CreatePurchaseRequest.Line line : input.lines()) {
            if (line.discount() == null || line.discount().signum() == 0) {
                continue;
            }
            if (line.discount().signum() < 0) {
                throw new OrderRuleViolation("El descuento de una línea no puede ser negativo.");
            }
            if (line.offerId() != null) {
                throw new OrderRuleViolation("Los descuentos por línea aplican a productos de la tienda propia.");
            }
            ownDiscounts.merge(line.skuId(), line.discount(), BigDecimal::add);
        }

        List<Item> cart = CartSplit.merge(input.lines().stream()
                .map(line -> new Item(line.skuId(), line.offerId(), null, line.quantity() == null ? 0 : line.quantity()))
                .toList());
        Map<Long, OfferQuote> quotes = new HashMap<>();
        for (Long offerId : CartSplit.offersInLockOrder(cart)) {
            OfferQuote quote = support.offers.lockForSale(company, offerId);
            if (!support.currency.equalsIgnoreCase(quote.currency())) {
                throw new OrderRuleViolation("La oferta de " + quote.sellerName() + " está en " + quote.currency()
                        + "; las compras se cobran en " + support.currency + ".");
            }
            quotes.put(offerId, quote);
        }
        List<Item> resolved = new ArrayList<>();
        for (Item item : cart) {
            if (item.offerId() == null) {
                resolved.add(item);
                continue;
            }
            OfferQuote quote = quotes.get(item.offerId());
            if (!quote.skuId().equals(item.skuId())) {
                throw new OrderRuleViolation("La oferta " + item.offerId() + " no corresponde al SKU " + item.skuId() + ".");
            }
            resolved.add(new Item(item.skuId(), item.offerId(), quote.sellerId(), item.quantity(), quote.consignment()));
        }
        List<Group> groups = CartSplit.groups(resolved);
        boolean hasOwn = groups.get(0).own();
        boolean hasExternal = groups.size() > (hasOwn ? 1 : 0);
        if (hasExternal && details.delivery() != null
                && DeliveryMethod.parse(details.delivery().method()) == DeliveryMethod.PICKUP) {
            throw new OrderRuleViolation("Los productos de vendedores externos los envía cada vendedor: la compra no admite "
                    + "retiro en tienda.");
        }
        if (!hasOwn && details.discount() != null && details.discount().type() != null
                && !"NONE".equalsIgnoreCase(details.discount().type())) {
            throw new OrderRuleViolation("Los descuentos y cupones aplican a productos de la tienda propia; esta compra no tiene.");
        }

        Instant now = Instant.now();
        SaveOrderDetailsDto.Customer customer = details.customer();
        long purchaseId = support.purchases.insert(company, new NewPurchase(PurchaseSupport.channelOf(details), support.currency,
                customer == null ? null : PurchaseSupport.clip(customer.name(), 200), customer == null ? null : PurchaseSupport.clip(customer.docType(), 10),
                customer == null ? null : PurchaseSupport.clip(customer.docNumber(), 30), customer == null ? null : PurchaseSupport.clip(customer.email(), 160),
                customer == null ? null : PurchaseSupport.clip(customer.phone(), 40)), actor.userId(), PurchaseSupport.clip(actor.displayName(), 120), now);
        PurchaseRow header = support.purchases.find(company, purchaseId).orElseThrow();
        Long ownSeller = support.offers.ownSeller(company).map(OfferStock.SellerRef::id).orElse(null);

        boolean first = true;
        for (Group group : groups) {
            if (group.own()) {
                List<CreateFullOrderDto.Line> lines = group.items().stream()
                        .map(item -> new CreateFullOrderDto.Line(null, item.skuId(), item.quantity(), ownDiscounts.get(item.skuId())))
                        .toList();
                OrderDto order = support.orders.createFull(new CreateFullOrderDto(PurchaseSupport.ownDetails(details, header.number()), lines));
                support.purchases.linkOrder(purchaseId, order.getId(), ownSeller);
                support.note(order.getId(), header.number(), null, actor);
            } else {
                OrderDto order = support.orders.createFull(new CreateFullOrderDto(
                        PurchaseSupport.sellerDetails(details, header.number(), first && !hasOwn), List.of()));
                support.purchases.linkOrder(purchaseId, order.getId(), group.sellerId());
                for (Item item : group.items()) {
                    support.addOfferLine(company, order.getId(), item, quotes.get(item.offerId()));
                }
                support.soporte.reprice(order.getId());
                support.note(order.getId(), header.number(), quotes.get(group.items().get(0).offerId()).sellerName(), actor);
            }
            first = false;
        }
        support.purchases.flush();
        return support.detail(support.purchases.find(company, purchaseId).orElseThrow());
    }
}
