package com.shop.payment.controller;


import com.shop.payment.dto.PaymentRequest;
import com.shop.payment.dto.PaymentResponse;
import com.shop.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
  private final PaymentService service;

  @GetMapping("/{id}")
  public PaymentResponse get(@PathVariable Long id) {
    return service.get(id);
  }

  @GetMapping("")
  public Page<PaymentResponse> list(
      @RequestParam Long orderId, @PageableDefault(sort = "id") Pageable page) {
    return service.list(orderId, page);
  }

  @PostMapping("/{id}/refund")
  public PaymentResponse refund(@PathVariable Long id) {
    return service.refund(id);
  }

  @PostMapping("")
  @ResponseStatus(HttpStatus.CREATED)
  public PaymentResponse create(@Valid @RequestBody PaymentRequest r) {
    return service.create(r);
  }
}
