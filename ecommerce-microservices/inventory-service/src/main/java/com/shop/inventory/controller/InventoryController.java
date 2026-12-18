package com.shop.inventory.controller;


import com.shop.inventory.dto.InventoryRequest;
import com.shop.inventory.dto.InventoryResponse;
import com.shop.inventory.dto.ReservationRequest;
import com.shop.inventory.dto.ReservationResponse;
import com.shop.inventory.dto.StockRequest;
import com.shop.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
  private final InventoryService service;

  @GetMapping("/{productId}")
  public InventoryResponse get(@PathVariable Long productId) {
    return service.get(productId);
  }

  @PostMapping("/{productId}/stock")
  public InventoryResponse add(@PathVariable Long productId, @Valid @RequestBody StockRequest r) {
    return service.add(productId, r);
  }

  @PostMapping("/{productId}/reservations")
  public ReservationResponse reserve(
      @PathVariable Long productId, @Valid @RequestBody ReservationRequest r) {
    return service.reserve(productId, r);
  }

  @PostMapping("/{productId}/reservations/{orderId}/release")
  public ReservationResponse release(@PathVariable Long productId, @PathVariable Long orderId) {
    return service.release(productId, orderId);
  }

  @PostMapping("/{productId}/reservations/{orderId}/confirm")
  public ReservationResponse confirm(@PathVariable Long productId, @PathVariable Long orderId) {
    return service.confirm(productId, orderId);
  }

  @PostMapping("")
  @ResponseStatus(HttpStatus.CREATED)
  public InventoryResponse create(@Valid @RequestBody InventoryRequest r) {
    return service.create(r);
  }
}
