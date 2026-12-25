package com.portfolio.modernizationdemo.service;

import com.portfolio.modernizationdemo.domain.CustomerOrder;
import com.portfolio.modernizationdemo.dto.OrderSummaryDto;
import com.portfolio.modernizationdemo.repository.CustomerOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderReportingService {

    private final CustomerOrderRepository orderRepository;

    // 1. LEGACY: N+1 JPA queries + blocking I/O on constrained platform threads
    @Transactional(readOnly = true)
    public List<OrderSummaryDto> getLegacyOrderReport() {
        simulateExternalTaxValidation(150);
        List<CustomerOrder> orders = orderRepository.findTop200ByOrderByIdDesc();
        String threadName = Thread.currentThread().toString();

        return orders.stream()
                .map(o -> new OrderSummaryDto(
                        o.getId(),
                        o.getCustomer().getName(),   // Triggers N+1 query #1
                        o.getCustomer().getTier(),
                        o.getItems().size(),         // Triggers N+1 query #2
                        o.getTotalAmount(),
                        o.getStatus(),
                        threadName
                ))
                .toList();
    }

    // 2. MODERN JAVA 21: Single JOIN FETCH query + Virtual Thread non-blocking I/O
    @Transactional(readOnly = true)
    public List<OrderSummaryDto> getModernOrderReport() {
        simulateExternalTaxValidation(150);
        List<CustomerOrder> orders = orderRepository.findRecentOrdersOptimized(PageRequest.of(0, 200));
        String threadName = Thread.currentThread().toString();

        return orders.stream()
                .map(o -> new OrderSummaryDto(
                        o.getId(),
                        o.getCustomer().getName(),
                        o.getCustomer().getTier(),
                        o.getItems().size(),
                        o.getTotalAmount(),
                        o.getStatus(),
                        threadName
                ))
                .toList();
    }

    private void simulateExternalTaxValidation(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
