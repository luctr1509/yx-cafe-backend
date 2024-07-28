package com.yx.cafe.dto.response;

import lombok.Data;

@Data
public class PaymentResponse {
    private String id;
    private String orderId;
    private String paymentId;
    private String payerId;
    private String payerEmail;
    private Double amount;
    private String paymentMethod;
    private String paymentTimestamp;
    private String paymentStatus;
    private String paymentDetails;
}
