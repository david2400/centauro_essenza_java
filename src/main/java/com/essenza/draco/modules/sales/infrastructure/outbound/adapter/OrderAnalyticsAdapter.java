package com.essenza.draco.modules.sales.infrastructure.outbound.adapter;

import com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.entity.OrderEntity;
import com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.entity.ProductOrderEntity;
import com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.repository.JpaOrderRepository;
import com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.repository.JpaProductOrderRepository;
import com.essenza.draco.shared.common.sales.OrderAnalytics;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Component
public class OrderAnalyticsAdapter implements OrderAnalytics {

    private final JpaOrderRepository orderRepository;
    private final JpaProductOrderRepository productOrderRepository;

    public OrderAnalyticsAdapter(JpaOrderRepository orderRepository,
                                 JpaProductOrderRepository productOrderRepository) {
        this.orderRepository = orderRepository;
        this.productOrderRepository = productOrderRepository;
    }

    @Override
    public List<OrderAnalyticsRow> findOrdersBetween(LocalDate startDate, LocalDate endDate) {
        Instant start = startDate.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant end = endDate.plusDays(1).atStartOfDay().minusNanos(1).toInstant(ZoneOffset.UTC);
        return orderRepository.findByCreatedAtBetween(start, end).stream()
                .map(order -> new OrderAnalyticsRow(order.getId(), order.getCreatedAt(), order.getTotal()))
                .toList();
    }

    @Override
    public int sumProductQuantity(List<Long> orderIds) {
        return productOrderRepository.findByOrderIdIn(orderIds).stream()
                .map(ProductOrderEntity::getQuantity)
                .filter(quantity -> quantity != null)
                .reduce(0, Integer::sum);
    }
}
