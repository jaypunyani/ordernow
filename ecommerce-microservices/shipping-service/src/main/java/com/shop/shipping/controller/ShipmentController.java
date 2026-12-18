package com.shop.shipping.controller;


import com.shop.shipping.dto.ShipmentRequest;
import com.shop.shipping.dto.ShipmentResponse;
import com.shop.shipping.dto.StatusRequest;
import com.shop.shipping.service.ShipmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
public class ShipmentController {
  private final ShipmentService service;

  @GetMapping("/{id}")
  public ShipmentResponse get(@PathVariable Long id) {
    return service.get(id);
  }

  @GetMapping("/order/{orderId}")
  public ShipmentResponse byOrder(@PathVariable Long orderId) {
    return service.byOrder(orderId);
  }

  @PatchMapping("/{id}/status")
  public ShipmentResponse status(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
    return service.status(id, r);
  }

  @PostMapping("/{id}/cancel")
  public ShipmentResponse cancel(@PathVariable Long id) {
    return service.cancel(id);
  }

  @PostMapping("")
  @ResponseStatus(HttpStatus.CREATED)
  public ShipmentResponse create(@Valid @RequestBody ShipmentRequest r) {
    return service.create(r);
  }
}
