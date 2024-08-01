package com.yx.cafe.service;

import com.yx.cafe.dto.request.PaymentExecuteRequest;
import com.yx.cafe.dto.response.*;
import com.yx.cafe.exception.BusinessException;
import com.yx.cafe.exception.DatabaseException;
import com.yx.cafe.exception.NotFoundException;
import com.yx.cafe.model.Payment;
import com.yx.cafe.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final PayPalService payPalService;

    public List<PaymentResponse> getAllPayments() {
        try {
            return paymentRepository.findAll().stream()
                    .map(this::mapToPaymentResponse)
                    .toList();
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve payments: " + e.getMessage());
        }
    }

    public PaymentResponse getPaymentById(String id) {
        try {
            Payment payment = paymentRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Payment not found with id: " + id));
            return mapToPaymentResponse(payment);
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve payment: " + e.getMessage());
        }
    }

    public PayPalPaymentInitiateResponse initiatePayment(String orderId) {
        try {
            OrderResponse order = orderService.getOrderById(orderId);

            PayPalPaymentInitiateResponse paypalResponse = payPalService.createPayment(
                    order.getTotal(),
                    "USD",
                    "Payment for Order ID: " + orderId
            );

            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setPaymentId(paypalResponse.getPaymentId());
            payment.setAmount(order.getTotal());
            payment.setPaymentMethod("PAYPAL");
            payment.setPaymentStatus("PENDING");

            paymentRepository.save(payment);

            return new PayPalPaymentInitiateResponse(
                    paypalResponse.getPaymentId(),
                    paypalResponse.getApprovalUrl()
            );

        } catch (Exception e) {
            throw new BusinessException("Failed to initiate payment: " + e.getMessage());
        }
    }

    public SuccessResponse executePayment(PaymentExecuteRequest request) {
        try {
            String paymentId = request.getPaymentId();
            String payerId = request.getPayerId();
            Payment payment = paymentRepository.findByPaymentId(paymentId)
                    .orElseThrow(() -> new NotFoundException("Payment not found"));

            PayPalPaymentExecuteResponse result = payPalService.executePayment(paymentId, payerId);

            payment.setPayerId(result.getPayerId());
            payment.setPayerEmail(result.getPayerEmail());
            payment.setPaymentStatus(result.getStatus());
            payment.setPaymentTimestamp(LocalDateTime.now().toString());
            payment.setPaymentDetails(result.getRawResponse());

            paymentRepository.save(payment);

            return new SuccessResponse("Payment executed successfully");
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Failed to execute payment: " + e.getMessage());
        }
    }

    private PaymentResponse mapToPaymentResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setOrderId(payment.getOrderId());
        response.setPaymentId(payment.getPaymentId());
        response.setPayerId(payment.getPayerId());
        response.setPayerEmail(payment.getPayerEmail());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentTimestamp(payment.getPaymentTimestamp());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setPaymentDetails(payment.getPaymentDetails());
        return response;
    }
}
