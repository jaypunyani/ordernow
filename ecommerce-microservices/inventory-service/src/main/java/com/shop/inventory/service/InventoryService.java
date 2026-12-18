package com.shop.inventory.service;



import com.shop.inventory.dto.InventoryRequest;
import com.shop.inventory.dto.InventoryResponse;
import com.shop.inventory.dto.ReservationRequest;
import com.shop.inventory.dto.ReservationResponse;
import com.shop.inventory.dto.StockRequest;
import com.shop.inventory.entity.Inventory;
import com.shop.inventory.entity.Reservation;
import com.shop.inventory.enums.Status;
import com.shop.inventory.mapper.InventoryMapper;
import com.shop.inventory.repository.InventoryRepository;
import com.shop.inventory.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class InventoryService {
  private final InventoryRepository repository;

  private ResponseStatusException missing() {
    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");
  }

  private void require(boolean valid, String message) {
    if (!valid) throw new ResponseStatusException(HttpStatus.CONFLICT, message);
  }

  @Transactional(readOnly = true)
  public InventoryResponse get(Long productId) {
    var e = repository.findByProductId(productId).orElseThrow(this::missing);
    return InventoryMapper.view(e);
  }

  private final ReservationRepository reservations;

  public InventoryResponse add(Long productId, StockRequest r) {
    var e = repository.findLockedByProductId(productId).orElseThrow(this::missing);
    require(
        (long) e.getAvailableQuantity() + e.getReservedQuantity() + r.quantity()
            <= Integer.MAX_VALUE,
        "Stock capacity exceeded");
    e.setAvailableQuantity(e.getAvailableQuantity() + r.quantity());
    repository.flush();
    return InventoryMapper.view(e);
  }

  public ReservationResponse reserve(Long productId, ReservationRequest r) {
    var e = repository.findLockedByProductId(productId).orElseThrow(this::missing);
    require(e.getAvailableQuantity() >= r.quantity(), "Insufficient stock");
    e.setAvailableQuantity(e.getAvailableQuantity() - r.quantity());
    e.setReservedQuantity(e.getReservedQuantity() + r.quantity());
    var hold = new Reservation();
    hold.setOrderId(r.orderId());
    hold.setProductId(productId);
    hold.setQuantity(r.quantity());
    hold.setStatus(Status.RESERVED);
    return InventoryMapper.view(reservations.saveAndFlush(hold));
  }

  public ReservationResponse release(Long productId, Long orderId) {
    var e = repository.findLockedByProductId(productId).orElseThrow(this::missing);
    var hold =
        reservations.findByOrderIdAndProductId(orderId, productId).orElseThrow(this::missing);
    require(hold.getStatus() == Status.RESERVED, "Reservation already closed");
    e.setReservedQuantity(e.getReservedQuantity() - hold.getQuantity());
    e.setAvailableQuantity(e.getAvailableQuantity() + hold.getQuantity());
    hold.setStatus(Status.RELEASED);
    return InventoryMapper.view(reservations.saveAndFlush(hold));
  }

  public ReservationResponse confirm(Long productId, Long orderId) {
    var e = repository.findLockedByProductId(productId).orElseThrow(this::missing);
    var hold =
        reservations.findByOrderIdAndProductId(orderId, productId).orElseThrow(this::missing);
    require(hold.getStatus() == Status.RESERVED, "Reservation already closed");
    e.setReservedQuantity(e.getReservedQuantity() - hold.getQuantity());
    hold.setStatus(Status.CONFIRMED);
    return InventoryMapper.view(reservations.saveAndFlush(hold));
  }

  public InventoryResponse create(InventoryRequest r) {
    var e = new Inventory();
    e.setProductId(r.productId());
    e.setAvailableQuantity(r.availableQuantity());
    e.setReservedQuantity(0);
    repository.saveAndFlush(e);
    log.info("Created Inventory {}", e.getId());
    repository.flush();
    return InventoryMapper.view(e);
  }
}
