package com.essenza.draco.modules.sales.application.services;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.product_order.CreateProductOrderDto;
import com.essenza.draco.modules.sales.application.dto.product_order.ProductOrderDto;
import com.essenza.draco.modules.sales.application.dto.product_order.UpdateProductOrderDto;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger;
import com.essenza.draco.modules.sales.application.output.repository.ProductOrderRepository;
import com.essenza.draco.modules.sales.application.services.order.OrderSoporte;
import com.essenza.draco.modules.sales.application.services.product_order.CreateProductOrderService;
import com.essenza.draco.modules.sales.application.services.product_order.DeleteProductOrderService;
import com.essenza.draco.modules.sales.application.services.product_order.FindProductOrderByIdService;
import com.essenza.draco.modules.sales.application.services.product_order.FindProductOrdersService;
import com.essenza.draco.modules.sales.application.services.product_order.ProductOrderSupport;
import com.essenza.draco.modules.sales.application.services.product_order.UpdateProductOrderService;
import com.essenza.draco.shared.common.catalog.SkuPricing;
import com.essenza.draco.shared.common.inventory.StockReservations;

/**
 * Fachada de las líneas de la orden: delega cada operación en su servicio especializado.
 * El constructor crudo compone los servicios internamente para las pruebas; en producción
 * Spring inyecta los servicios por operación, que llevan las anotaciones transaccionales.
 */
@Service
public class ProductOrderServiceImpl {

    private final CreateProductOrderService createService;
    private final UpdateProductOrderService updateService;
    private final DeleteProductOrderService deleteService;
    private final FindProductOrderByIdService findByIdService;
    private final FindProductOrdersService findAllService;

    @Autowired
    public ProductOrderServiceImpl(CreateProductOrderService createService, UpdateProductOrderService updateService,
                                   DeleteProductOrderService deleteService, FindProductOrderByIdService findByIdService,
                                   FindProductOrdersService findAllService) {
        this.createService = createService;
        this.updateService = updateService;
        this.deleteService = deleteService;
        this.findByIdService = findByIdService;
        this.findAllService = findAllService;
    }

    /** Constructor crudo para las pruebas: compone los servicios sin transacciones. */
    public ProductOrderServiceImpl(ProductOrderRepository productOrderRepository, OrderLedger ledger, SkuPricing skuPricing,
                                   StockReservations reservations,
                                   @Value("${essenza.orders.reservation-ttl:PT24H}") Duration reservationTtl,
                                   OrderSoporte soporte) {
        ProductOrderSupport support = new ProductOrderSupport(ledger, reservations, reservationTtl, soporte);
        this.createService = new CreateProductOrderService(support, skuPricing);
        this.updateService = new UpdateProductOrderService(support, skuPricing);
        this.deleteService = new DeleteProductOrderService(support);
        this.findByIdService = new FindProductOrderByIdService(productOrderRepository);
        this.findAllService = new FindProductOrdersService(productOrderRepository);
    }

    public ProductOrderDto create(CreateProductOrderDto input) {
        return createService.create(input);
    }

    /** Agrega la línea; {@code audit} = false al crear la orden completa (la creación ya queda registrada). */
    public ProductOrderDto create(CreateProductOrderDto input, boolean audit) {
        return createService.create(input, audit);
    }

    public ProductOrderDto update(Long id, UpdateProductOrderDto input) {
        return updateService.update(id, input);
    }

    public boolean deleteById(Long id) {
        return deleteService.deleteById(id);
    }

    public Optional<ProductOrderDto> findById(Long id) {
        return findByIdService.findById(id);
    }

    public List<ProductOrderDto> findAll() {
        return findAllService.findAll();
    }

    public List<ProductOrderDto> findByOrderId(Long orderId) {
        return findAllService.findByOrderId(orderId);
    }
}
