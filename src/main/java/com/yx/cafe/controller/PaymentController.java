package com.yx.cafe.controller;

import com.yx.cafe.dto.request.PaymentExecuteRequest;
import com.yx.cafe.dto.response.PayPalPaymentInitiateResponse;
import com.yx.cafe.dto.response.PaymentResponse;
import com.yx.cafe.dto.response.SuccessResponse;
import com.yx.cafe.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable String id) {
        return ResponseEntity.ok(paymentService.getPaymentById(id));
    }

    @PostMapping("/initiate/{orderId}")
    public ResponseEntity<PayPalPaymentInitiateResponse> initiatePayment(@PathVariable String orderId) {
        return ResponseEntity.ok(paymentService.initiatePayment(orderId));
    }

    @PostMapping("/execute")
    public ResponseEntity<SuccessResponse> executePayment(
            @Valid @RequestBody PaymentExecuteRequest request) {
        return ResponseEntity.ok(paymentService.executePayment(request));
    }
}
