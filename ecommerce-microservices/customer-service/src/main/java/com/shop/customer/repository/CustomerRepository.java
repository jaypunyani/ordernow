package com.shop.customer.repository;

import com.shop.customer.entity.Customer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  java.util.Optional<Customer> findLockedById(Long id);
}
