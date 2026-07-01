package org.example.session13.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.session13.dto.payment.PaymentRequest;
import org.example.session13.dto.payment.PaymentResponse;
import org.example.session13.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(
            @Valid @RequestBody PaymentRequest request,
            Principal principal
    ) {
        return ResponseEntity.ok(paymentService.processPayment(request, principal.getName()));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<PaymentResponse> getPaymentByBookingId(
            @PathVariable Long bookingId,
            Principal principal
    ) {
        return ResponseEntity.ok(paymentService.getPaymentByBookingId(bookingId, principal.getName()));
    }
}
