package com.yx.cafe.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PayPalPaymentInitiateResponse {
    private String paymentId;
    private String approvalUrl;
}
