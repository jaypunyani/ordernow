package com.shop.inventory.repository;




import com.shop.inventory.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
  java.util.Optional<Reservation> findByOrderIdAndProductId(Long orderId, Long productId);
}
