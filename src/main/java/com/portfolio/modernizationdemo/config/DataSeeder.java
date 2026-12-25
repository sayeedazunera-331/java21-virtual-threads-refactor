package com.portfolio.modernizationdemo.config;

import com.portfolio.modernizationdemo.domain.*;
import com.portfolio.modernizationdemo.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final CustomerOrderRepository orderRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (orderRepository.count() > 0) {
            log.info("Database already seeded with {} orders.", orderRepository.count());
            return;
        }

        log.info("Seeding 50 customers and 2,000 orders into SQL Server...");
        String[] tiers = {"STANDARD", "GOLD", "ENTERPRISE"};
        List<Customer> customers = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            customers.add(Customer.builder()
                    .name("Enterprise Client " + i)
                    .tier(tiers[i % 3])
                    .build());
        }
        customers = customerRepository.saveAll(customers);

        Random random = new Random(42);
        List<CustomerOrder> orders = new ArrayList<>();
        for (int i = 1; i <= 2000; i++) {
            Customer customer = customers.get(random.nextInt(customers.size()));
            CustomerOrder order = CustomerOrder.builder()
                    .customer(customer)
                    .status(i % 10 == 0 ? "PENDING_REVIEW" : "COMPLETED")
                    .totalAmount(BigDecimal.valueOf(150 + random.nextInt(5000)))
                    .createdAt(LocalDateTime.now().minusHours(random.nextInt(720)))
                    .build();

            for (int j = 1; j <= 3; j++) {
                order.getItems().add(OrderItem.builder()
                        .order(order)
                        .productName("Cloud License SKU-" + j)
                        .quantity(j)
                        .price(BigDecimal.valueOf(50 * j))
                        .build());
            }
            orders.add(order);
        }
        orderRepository.saveAll(orders);
        log.info("Database seeding completed: 2,000 orders created.");
    }
}
