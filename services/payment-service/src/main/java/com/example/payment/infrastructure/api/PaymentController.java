package com.example.payment.infrastructure.api;

import com.example.common.domain.Money;
import com.example.common.dto.ErrorResponse;
import com.example.payment.application.service.PaymentReservationService;
import com.example.payment.domain.model.PaymentReservation;
import com.example.payment.domain.model.PaymentStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 支付 REST 控制器.
 */
@RestController
@RequestMapping("/api/v1/reservations")
public class PaymentController {

    private static final Logger log =
        LoggerFactory.getLogger(PaymentController.class);

    private final PaymentReservationService paymentService;

    public PaymentController(PaymentReservationService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentReservationResponse> reserve(
            @Valid @RequestBody ReservePaymentRequest request
    ) {
        log.info("Reserving payment for order: {}", request.orderId);

        Money amount = new Money(request.amount, "TWD");
        PaymentReservation reservation = paymentService.reserve(
            request.orderId,
            request.customerId,
            amount
        );

        return ResponseEntity.ok(PaymentReservationResponse.from(reservation));
    }

    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<?> confirm(@PathVariable UUID orderId) {
        log.info("Confirming payment for order: {}", orderId);

        try {
            PaymentReservation reservation = paymentService.confirm(orderId);
            return ResponseEntity.ok(
                PaymentReservationResponse.from(reservation)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of("NOT_FOUND", e.getMessage()));
        }
    }

    @PostMapping("/{orderId}/release")
    public ResponseEntity<?> release(@PathVariable UUID orderId) {
        log.info("Releasing payment for order: {}", orderId);

        try {
            PaymentReservation reservation = paymentService.release(orderId);
            return ResponseEntity.ok(
                PaymentReservationResponse.from(reservation)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of("NOT_FOUND", e.getMessage()));
        }
    }

    record ReservePaymentRequest(
        @NotNull UUID orderId,
        @NotBlank String customerId,
        @NotNull @Positive BigDecimal amount
    ) {}

    record PaymentReservationResponse(
        UUID reservationId,
        UUID orderId,
        String customerId,
        BigDecimal amount,
        PaymentStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        static PaymentReservationResponse from(PaymentReservation r) {
            return new PaymentReservationResponse(
                r.getReservationId(),
                r.getOrderId(),
                r.getCustomerId(),
                r.getAmount().amount(),
                r.getStatus(),
                r.getCreatedAt(),
                r.getUpdatedAt()
            );
        }
    }
}
