package com.shop.payment.service;

import com.shop.payment.dto.PaymentRequest;
import com.shop.payment.dto.PaymentResponse;
import com.shop.payment.entity.Payment;
import com.shop.payment.enums.Status;
import com.shop.payment.mapper.PaymentMapper;
import com.shop.payment.repository.PaymentRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {
  private final PaymentRepository repository;

  private ResponseStatusException missing() {
    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");
  }

  private void require(boolean valid, String message) {
    if (!valid) throw new ResponseStatusException(HttpStatus.CONFLICT, message);
  }

  @Transactional(readOnly = true)
  public PaymentResponse get(Long id) {
    var e = repository.findById(id).orElseThrow(this::missing);
    return PaymentMapper.view(e);
  }

  @Transactional(readOnly = true)
  public Page<PaymentResponse> list(Long orderId, Pageable page) {
    return repository.findByOrderId(orderId, page).map(PaymentMapper::view);
  }

  public PaymentResponse refund(Long id) {
    var e = repository.findLockedById(id).orElseThrow(this::missing);
    require(e.getStatus() == Status.SUCCESS, "Only successful payments can be refunded");
    e.setStatus(Status.REFUNDED);
    repository.flush();
    return PaymentMapper.view(e);
  }

  public PaymentResponse create(PaymentRequest r) {
    var e = new Payment();
    e.setOrderId(r.orderId());
    e.setAmount(r.amount());
    e.setPaymentMethod(r.paymentMethod().strip());
    e.setTransactionReference(UUID.randomUUID().toString());
    e.setStatus(r.simulateFailure() ? Status.FAILED : Status.SUCCESS);
    repository.saveAndFlush(e);
    log.info("Created Payment {}", e.getId());
    repository.flush();
    return PaymentMapper.view(e);
  }
}
