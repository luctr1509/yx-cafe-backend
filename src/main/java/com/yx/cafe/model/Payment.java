package com.yx.cafe.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "payments")
public class Payment {

    @Id
    private String id; // Unique identifier for the payment record

    private String orderId; // Reference to the associated Order (foreign key)

    private String paymentId; // External payment gateway ID (e.g., from PayPal, Stripe)
    private String payerId; // ID of the payer from the payment gateway (e.g., PayPal)
    private String payerEmail; // Email address of the payer

    private double amount; // Amount paid
    private String paymentMethod; // Type of payment (e.g., 'PAYPAL', 'CREDIT_CARD')
    private String paymentTimestamp; // Timestamp of transaction completion
    private String paymentStatus; // Status of the payment (e.g., PENDING, COMPLETED, FAILED)

    private String paymentDetails; // Optional: store raw response or metadata from the payment gateway
}
