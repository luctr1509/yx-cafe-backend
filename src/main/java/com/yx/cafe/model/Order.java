package com.yx.cafe.model;

import com.yx.cafe.enums.PaymentMethod;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Document(collection = "orders")
public class Order {

    @Id
    private String id;

    private List<OrderItem> items;

    private double total;
    private String recipientName;
    private String recipientPhone;
    private String shippingAddress;

    private LocalDateTime createdAt;
    private PaymentMethod paymentMethod; //COD, PAYPAL

    private String creatorId; //userId of the creator
}