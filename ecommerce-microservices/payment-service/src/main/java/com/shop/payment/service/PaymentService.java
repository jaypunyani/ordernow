package com.shop.payment.service;

import com.shop.payment.dto.PaymentGatewayResponse;
import com.shop.payment.dto.PaymentRequest;
import com.shop.payment.dto.PaymentResponse;
import com.shop.payment.entity.Payment;
import com.shop.payment.enums.PaymentMethod;
import com.shop.payment.enums.Status;
import com.shop.payment.events.InventoryReservedEvent;
import com.shop.payment.events.PaymentCompletedEvent;
import com.shop.payment.events.PaymentFailedEvent;
import com.shop.payment.mapper.PaymentMapper;
import com.shop.payment.repository.PaymentRepository;

import java.util.Optional;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PaymentService {

    private final PaymentRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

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


    @Transactional
    public PaymentResponse create(PaymentRequest r) {

        log.info("Initiating payment for order: {}", r.orderId());

        // 1. Check existing payment
        Optional<Payment> existing =
                repository.findByOrderId(r.orderId());

        if (existing.isPresent()
                && existing.get().getStatus() == Status.SUCCESS) {

            log.info("Payment already completed for order: {}",
                    r.orderId());

            return PaymentMapper.view(existing.get());
        }

        // 2. Create payment entity
        Payment payment = new Payment();

        payment.setOrderId(r.orderId());
        payment.setAmount(r.amount());
        payment.setPaymentMethod(r.paymentMethod());

        // 3. Generate transaction reference
        payment.setTransactionReference(
                UUID.randomUUID().toString()
        );

        // 4. Set initial status
        payment.setStatus(Status.PENDING);

        // 5. Save initial payment record
        repository.save(payment);

        try {

            // 6. Process payment through gateway
            boolean paymentSuccess = !r.simulateFailure();

            if (paymentSuccess) {

                payment.setStatus(Status.SUCCESS);

                log.info("Payment successful for order: {}",
                        r.orderId());

            } else {

                payment.setStatus(Status.FAILED);

                log.warn("Payment failed for order: {}",
                        r.orderId());
            }

            // 7. Update payment record
            repository.save(payment);

            log.info("Payment processed. PaymentId: {}, Status: {}",
                    payment.getId(), payment.getStatus());

            // 8. Return response
            return PaymentMapper.view(payment);

        } catch (Exception ex) {

            log.error("Payment processing error for order: {}",
                    r.orderId(), ex);

            payment.setStatus(Status.UNKNOWN);
            repository.save(payment);

            throw ex;
        }
    }

    public void processPayment(InventoryReservedEvent event) {

        if (!"RESERVED".equals(event.getStatus())) {
            log.warn("Inventory not reserved for order: {}",
                    event.getOrderId());
            return;
        }

        String orderId = event.getOrderId().toString();

        log.info("Processing payment for order: {}", orderId);
        if (repository.existsByOrderId(Long.valueOf(orderId))) {
            log.info("Payment already processed for order: {}", orderId);
            return;
        }

        try{
            // 1. Call payment gateway
            PaymentGatewayResponse response = new PaymentGatewayResponse();
            response.setTransactionId("g13hc9282hq18900payment");
            response.setPaymentMethod(PaymentMethod.UPI);
//                paymentGateway.processPayment(
//                        orderId,
//                        event.getAmount()
//                );
            // 2. Save payment details
            Payment payment = new Payment();

            payment.setOrderId(Long.valueOf(orderId));
            payment.setAmount(event.getAmount());
            payment.setStatus(Status.SUCCESS);
            payment.setPaymentMethod(response.getPaymentMethod());

            repository.save(payment);


            // 3. Publish PaymentCompleted or PaymentFailed
            PaymentCompletedEvent completedEvent =
                    new PaymentCompletedEvent();

            completedEvent.setOrderId(Long.valueOf(orderId));
            completedEvent.setTransactionId(response.getTransactionId());
            completedEvent.setAmount(event.getAmount());
            completedEvent.setPaymentStatus(Status.SUCCESS.name());

            kafkaTemplate.send(
                    "payment-completed-topic",
                    orderId,
                    completedEvent
            );
            log.info("Payment Event published successfully...");
        }
        catch (Exception ex){
            log.error("Payment failed for order: {}",
                    orderId, ex);

            // 5. Save failed payment details
            Payment payment = new Payment();

            payment.setOrderId(Long.valueOf(orderId));
            payment.setAmount(event.getAmount());
            payment.setStatus(Status.FAILED);
            payment.setFailureReason(ex.getMessage());

            repository.save(payment);
            // 6. Publish PaymentFailedEvent
            PaymentFailedEvent failedEvent =
                    new PaymentFailedEvent();

            failedEvent.setOrderId(orderId);
            failedEvent.setAmount(event.getAmount());
            failedEvent.setStatus("FAILED");
            failedEvent.setReason(ex.getMessage());

            kafkaTemplate.send(
                    "payment-failed-topic",
                    orderId,
                    failedEvent
            );
        }

    }
}
