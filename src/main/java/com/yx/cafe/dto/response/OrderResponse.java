package com.yx.cafe.dto.response;

import com.yx.cafe.enums.PaymentMethod;
import com.yx.cafe.model.OrderItem;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponse {
    private String id;
    private List<OrderItem> items;
    private double total;
    private String recipientName;
    private String recipientPhone;
    private String shippingAddress;
    private LocalDateTime createdAt;
    private PaymentMethod paymentMethod;
    private String creatorId;
}
