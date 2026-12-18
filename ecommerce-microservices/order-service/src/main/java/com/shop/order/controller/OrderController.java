package com.shop.order.controller;


import com.shop.order.dto.OrderRequest;
import com.shop.order.dto.OrderResponse;
import com.shop.order.dto.StatusRequest;
import com.shop.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
  private final OrderService service;

  @GetMapping("/{id}")
  public OrderResponse get(@PathVariable Long id) {
    return service.get(id);
  }

  @GetMapping("")
  public Page<OrderResponse> list(
      @RequestParam(required = false) Long customerId,
      @PageableDefault(sort = "id") Pageable page) {
    return service.list(customerId, page);
  }

  @PatchMapping("/{id}/status")
  public OrderResponse status(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
    return service.status(id, r);
  }

  @PostMapping("/{id}/cancel")
  public OrderResponse cancel(@PathVariable Long id) {
    return service.cancel(id);
  }

  @PostMapping("")
  @ResponseStatus(HttpStatus.CREATED)
  public OrderResponse create(@Valid @RequestBody OrderRequest r) {
    return service.create(r);
  }
}
