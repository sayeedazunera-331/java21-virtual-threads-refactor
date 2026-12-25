package com.portfolio.modernizationdemo.repository;

import com.portfolio.modernizationdemo.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
