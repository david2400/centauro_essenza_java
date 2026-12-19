package com.essenza.draco.modules.sales.application.services;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.order.ChangeOrderStatusDto;
import com.essenza.draco.modules.sales.application.dto.order.CreateOrderDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.dto.order.OrderReservationDto;
import com.essenza.draco.modules.sales.application.dto.order.UpdateOrderDto;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger;
import com.essenza.draco.modules.sales.application.output.repository.OrderRepository;
import com.essenza.draco.modules.sales.application.services.order.ChangeOrderStatusService;
import com.essenza.draco.modules.sales.application.services.order.CreateOrderService;
import com.essenza.draco.modules.sales.application.services.order.DeleteOrderService;
import com.essenza.draco.modules.sales.application.services.order.ExpireOrderReservationsService;
import com.essenza.draco.modules.sales.application.services.order.FindOrderByIdService;
import com.essenza.draco.modules.sales.application.services.order.FindOrderReservationsService;
import com.essenza.draco.modules.sales.application.services.order.FindOrdersService;
import com.essenza.draco.modules.sales.application.services.order.OrderCrudSupport;
import com.essenza.draco.modules.sales.application.services.order.OrderSoporte;
import com.essenza.draco.modules.sales.application.services.order.OrderTransitions;
import com.essenza.draco.modules.sales.application.services.order.UpdateOrderService;
import com.essenza.draco.shared.common.inventory.StockReservations;
import com.essenza.draco.shared.common.marketplace.OfferStock;

/**
 * Fachada del ciclo de vida de la orden: delega cada operación en su servicio especializado.
 * El constructor crudo compone los servicios internamente para las pruebas; en producción
 * Spring inyecta los servicios por operación, que llevan las anotaciones transaccionales.
 */
@Service
public class OrderServiceImpl {

    private final CreateOrderService createService;
    private final UpdateOrderService updateService;
    private final DeleteOrderService deleteService;
    private final FindOrderByIdService findByIdService;
    private final FindOrdersService findAllService;
    private final ChangeOrderStatusService changeStatusService;
    private final ExpireOrderReservationsService expireService;
    private final FindOrderReservationsService reservationsService;

    @Autowired
    public OrderServiceImpl(CreateOrderService createService, UpdateOrderService updateService, DeleteOrderService deleteService,
                            FindOrderByIdService findByIdService, FindOrdersService findAllService,
                            ChangeOrderStatusService changeStatusService, ExpireOrderReservationsService expireService,
                            FindOrderReservationsService reservationsService) {
        this.createService = createService;
        this.updateService = updateService;
        this.deleteService = deleteService;
        this.findByIdService = findByIdService;
        this.findAllService = findAllService;
        this.changeStatusService = changeStatusService;
        this.expireService = expireService;
        this.reservationsService = reservationsService;
    }

    /** Constructor crudo para las pruebas: compone los servicios sin transacciones. */
    public OrderServiceImpl(OrderRepository orderRepository, OrderLedger ledger, StockReservations reservations,
                            @Value("${essenza.orders.reservation-ttl:PT24H}") Duration reservationTtl,
                            OrderTransitions transitions, OrderSoporte soporte, OfferStock offers) {
        OrderCrudSupport support = new OrderCrudSupport(ledger, soporte);
        this.createService = new CreateOrderService(support, ledger);
        this.changeStatusService = new ChangeOrderStatusService(support, transitions);
        this.updateService = new UpdateOrderService(support, ledger, changeStatusService);
        this.deleteService = new DeleteOrderService(support, orderRepository, reservations);
        this.findByIdService = new FindOrderByIdService(soporte);
        this.findAllService = new FindOrdersService(orderRepository);
        this.expireService = new ExpireOrderReservationsService(support, ledger, reservations, offers, reservationTtl);
        this.reservationsService = new FindOrderReservationsService(orderRepository, reservations);
    }

    public OrderDto create(CreateOrderDto input) {
        return createService.create(input);
    }

    public OrderDto update(Long id, UpdateOrderDto input) {
        return updateService.update(id, input);
    }

    public OrderDto changeStatus(Long id, ChangeOrderStatusDto input) {
        return changeStatusService.changeStatus(id, input);
    }

    public boolean deleteById(Long id) {
        return deleteService.deleteById(id);
    }

    public Optional<OrderDto> findById(Long id) {
        return findByIdService.findById(id);
    }

    public List<OrderDto> findAll() {
        return findAllService.findAll();
    }

    public List<OrderReservationDto> reservations(Long orderId) {
        return reservationsService.reservations(orderId);
    }

    public List<Long> findExpired() {
        return expireService.findExpired();
    }

    public boolean cancelExpired(Long orderId) {
        return expireService.cancelExpired(orderId);
    }
}
