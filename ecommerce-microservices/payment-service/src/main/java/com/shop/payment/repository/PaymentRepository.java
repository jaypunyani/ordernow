package com.shop.payment.repository;

import com.shop.payment.entity.Payment;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  java.util.Optional<Payment> findLockedById(Long id);

  Page<Payment> findByOrderId(Long id, Pageable page);

  Optional<Payment> findByOrderId(Long orderId);

  boolean existsByOrderId(Long orderId);

  //gateway reference means transaction id
  Optional<Payment> findByTransactionReference(
          String transactionReference
  );
}
