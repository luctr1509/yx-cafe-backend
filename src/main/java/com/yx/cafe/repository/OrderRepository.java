package com.yx.cafe.repository;

import com.yx.cafe.dto.response.OrderResponse;
import com.yx.cafe.model.Order;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface OrderRepository extends MongoRepository<Order, String> {
    @Aggregation(pipeline = {
            "{ $match: { createdAt: { $exists: true }, $expr: { $eq: [{ $year: '$createdAt' }, ?0] } } }",
            "{ $group: { _id: { $month: '$createdAt' }, total: { $sum: '$total' } } }",
            "{ $project: { month: '$_id', revenue: '$total', _id: 0 } }",
            "{ $sort: { 'month': 1 } }"
    })
    List<MonthlyRevenue> findMonthlyRevenueByYear(int year);

    List<OrderResponse> findByCreatorId(String creatorId);

    interface MonthlyRevenue {
        Integer getMonth();
        Double getRevenue();
    }

    @Aggregation(pipeline = {
            "{ $match: { createdAt: { $exists: true }, $expr: { $eq: [{ $year: '$createdAt' }, ?0] } } }",
            "{ $group: { _id: { $month: '$createdAt' }, totalRevenue: { $sum: '$total' }, totalOrders: { $sum: 1 } } }",
            "{ $project: { month: '$_id', totalRevenue: 1, totalOrders: 1, _id: 0 } }"
    })
    List<MonthlyStats> findMonthlyStatsByYear(int year);

    interface MonthlyStats {
        Integer getMonth();
        Double getTotalRevenue();
        Integer getTotalOrders();
    }
}
