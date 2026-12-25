package com.portfolio.modernizationdemo.repository;

import com.portfolio.modernizationdemo.domain.CustomerOrder;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    // LEGACY: Triggers classic JPA N+1 query explosion when accessing customer & items
    List<CustomerOrder> findTop200ByOrderByIdDesc();

    // MODERN: Single round-trip JOIN FETCH eliminating all N+1 queries
    @Query("SELECT DISTINCT o FROM CustomerOrder o JOIN FETCH o.customer LEFT JOIN FETCH o.items ORDER BY o.id DESC")
    List<CustomerOrder> findRecentOrdersOptimized(Pageable pageable);
}
