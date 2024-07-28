package com.yx.cafe.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PaymentExecuteRequest {
    @NotNull(message = "Payment ID is required")
    private String paymentId;
    @NotNull(message = "Payer ID is required")
    private String payerId;
}
