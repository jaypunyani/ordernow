package com.shop.shipping.repository;

import com.shop.shipping.entity.Shipment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  java.util.Optional<Shipment> findLockedById(Long id);

  java.util.Optional<Shipment> findFirstByOrderIdOrderByIdDesc(Long id);

  boolean existsByOrderId(Long orderId);
}
