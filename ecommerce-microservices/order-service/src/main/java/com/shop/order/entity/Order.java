package com.shop.order.entity;

import com.shop.order.enums.Status;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Getter
@Setter
@Entity
@Table(name = "orders")
public class Order {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long customerId;
  private BigDecimal totalAmount;

  @Enumerated(EnumType.STRING)
  private Status status;

  @CreationTimestamp private Instant createdAt;
  @UpdateTimestamp private Instant updatedAt;

  @OneToMany(mappedBy = "orderId")
  @OrderBy("id")
  private List<OrderItem> items;
}
