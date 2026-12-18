package com.shop.inventory.repository;

import com.shop.inventory.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  java.util.Optional<Inventory> findLockedByProductId(Long id);

  java.util.Optional<Inventory> findByProductId(Long id);
}
