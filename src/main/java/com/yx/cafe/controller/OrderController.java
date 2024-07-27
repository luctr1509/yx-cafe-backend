package com.yx.cafe.controller;

import com.yx.cafe.dto.request.OrderCreateRequest;
import com.yx.cafe.dto.response.MonthlyRevenueResponse;
import com.yx.cafe.dto.response.MonthlyStatsResponse;
import com.yx.cafe.dto.response.OrderCreateResponse;
import com.yx.cafe.dto.response.OrderResponse;
import com.yx.cafe.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable String id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/history")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<OrderResponse>> getHistoryOrders() {
        return ResponseEntity.ok(orderService.getHistoryOrders());
    }

    @PostMapping
    public ResponseEntity<OrderCreateResponse> createOrder(
            @Valid @RequestBody OrderCreateRequest request) {
        return ResponseEntity.ok(orderService.createOrder(request));
    }

    @GetMapping("/yearly-revenue/{year}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MonthlyRevenueResponse>> getYearlyRevenue(@PathVariable int year) {
        return ResponseEntity.ok(orderService.getYearlyRevenue(year));
    }

    @GetMapping("/monthly-stats/{month}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MonthlyStatsResponse> getMonthlyStats(@PathVariable int month) {
        return ResponseEntity.ok(orderService.getMonthlyStats(month));
    }
}
