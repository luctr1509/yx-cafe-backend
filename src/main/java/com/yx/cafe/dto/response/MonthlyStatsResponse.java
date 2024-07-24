package com.yx.cafe.dto.response;

import lombok.Data;

@Data
public class MonthlyStatsResponse {
    private double totalRevenue;
    private double revenueChangePercent;
    private int totalOrders;
    private double ordersChangePercent;
}
