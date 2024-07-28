package com.yx.cafe.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PayPalPaymentExecuteResponse {
    private String payerId;
    private String payerEmail;
    private String status;
    private String rawResponse;
}