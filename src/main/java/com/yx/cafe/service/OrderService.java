package com.yx.cafe.service;

import com.yx.cafe.dto.request.OrderCreateRequest;
import com.yx.cafe.dto.response.MonthlyRevenueResponse;
import com.yx.cafe.dto.response.MonthlyStatsResponse;
import com.yx.cafe.dto.response.OrderCreateResponse;
import com.yx.cafe.dto.response.OrderResponse;
import com.yx.cafe.exception.BusinessException;
import com.yx.cafe.exception.DatabaseException;
import com.yx.cafe.exception.NotFoundException;
import com.yx.cafe.model.Order;
import com.yx.cafe.model.security.UserPrincipal;
import com.yx.cafe.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;

    public List<OrderResponse> getAllOrders() {
        try {
            return orderRepository.findAll().stream()
                    .map(this::mapToOrderResponse)
                    .toList();
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve orders: " + e.getMessage());
        }
    }

    public List<OrderResponse> getHistoryOrders() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            String loggedInUserId = userPrincipal.getId();

            return orderRepository.findByCreatorId(loggedInUserId);
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve orders: " + e.getMessage());
        }
    }

    public OrderResponse getOrderById(String id) {
        try {
            Order order = orderRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Order not found with id: " + id));
            return mapToOrderResponse(order);
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve order: " + e.getMessage());
        }
    }

    public OrderCreateResponse createOrder(OrderCreateRequest request) {
        try {
            // Get current user if authenticated, otherwise set creatorId to null for anonymous
            String creatorId = null;

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()
                    && !(authentication.getPrincipal() instanceof String)) {
                UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
                creatorId = userPrincipal.getId();
            }

            // Validate items
            if (request.getItems() == null || request.getItems().isEmpty()) {
                throw new BusinessException("Order must contain at least one item");
            }

            // Calculate total
            double total = request.getItems().stream()
                    .mapToDouble(item -> {
                        if (item.getSelectedVariant() == null) {
                            throw new BusinessException("Selected variant is required for all items");
                        }
                        return item.getSelectedVariant().getPrice() * item.getQuantity();
                    })
                    .sum();

            // Create order
            Order order = new Order();
            order.setItems(request.getItems());
            order.setTotal(total);
            order.setRecipientName(request.getRecipientName());
            order.setRecipientPhone(request.getRecipientPhone());
            order.setShippingAddress(request.getShippingAddress());
            order.setPaymentMethod(request.getPaymentMethod());
            order.setCreatedAt(LocalDateTime.now());
            order.setCreatorId(creatorId); // Will be null for anonymous users

            orderRepository.save(order);
            return new OrderCreateResponse(order.getId());

        } catch (BusinessException e) {
            throw e; // Re-throw validation exceptions
        } catch (Exception e) {
            throw new DatabaseException("Failed to create order: " + e.getMessage());
        }
    }

    private OrderResponse mapToOrderResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setItems(order.getItems());
        response.setTotal(order.getTotal());
        response.setRecipientName(order.getRecipientName());
        response.setRecipientPhone(order.getRecipientPhone());
        response.setShippingAddress(order.getShippingAddress());
        response.setCreatedAt(order.getCreatedAt());
        response.setPaymentMethod(order.getPaymentMethod());
        response.setCreatorId(order.getCreatorId());
        return response;
    }

    public List<MonthlyRevenueResponse> getYearlyRevenue(int year) {
        try {
            List<OrderRepository.MonthlyRevenue> monthlyRevenues = orderRepository.findMonthlyRevenueByYear(year);

            String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

            // Create a map of existing months for easy lookup
            Map<Integer, Double> revenueMap = monthlyRevenues.stream()
                    .filter(mr -> mr.getMonth() != null)
                    .collect(Collectors.toMap(
                            OrderRepository.MonthlyRevenue::getMonth,
                            OrderRepository.MonthlyRevenue::getRevenue
                    ));

            return IntStream.rangeClosed(1, 12)
                    .mapToObj(month -> {
                        MonthlyRevenueResponse response = new MonthlyRevenueResponse();
                        response.setMonth(String.format("%s %d", monthNames[month - 1], year));
                        response.setRevenue(revenueMap.getOrDefault(month, 0.0));
                        return response;
                    })
                    .toList();
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve yearly revenue: " + e.getMessage());
        }
    }

    public MonthlyStatsResponse getMonthlyStats(int month) {
        try {
            if (month < 1 || month > 12) {
                throw new BusinessException("Month must be between 1 and 12");
            }
            int currentYear = LocalDateTime.now().getYear();
            List<OrderRepository.MonthlyStats> monthlyStats = orderRepository.findMonthlyStatsByYear(currentYear);

            // Create maps for revenue and orders
            Map<Integer, Double> revenueMap = new HashMap<>();
            Map<Integer, Integer> ordersMap = new HashMap<>();

            monthlyStats.forEach(stat -> {
                if (stat.getMonth() != null) {
                    revenueMap.put(stat.getMonth(), stat.getTotalRevenue());
                    ordersMap.put(stat.getMonth(), stat.getTotalOrders());
                }
            });

            // Current month data
            double currentMonthRevenue = revenueMap.getOrDefault(month, 0.0);
            int currentMonthOrders = ordersMap.getOrDefault(month, 0);

            // Previous month data
            int previousMonth = month - 1;
            double previousMonthRevenue = 0.0;
            int previousMonthOrders = 0;

            if (previousMonth > 0) {
                previousMonthRevenue = revenueMap.getOrDefault(previousMonth, 0.0);
                previousMonthOrders = ordersMap.getOrDefault(previousMonth, 0);
            }

            // Calculate percentage changes
            double revenuePercentageChange = calculatePercentageChange(
                    currentMonthRevenue, previousMonthRevenue);
            double ordersPercentageChange = calculatePercentageChange(
                    (double) currentMonthOrders, (double) previousMonthOrders);

            MonthlyStatsResponse response = new MonthlyStatsResponse();
            response.setTotalRevenue(currentMonthRevenue);
            response.setRevenueChangePercent(roundToTwoDecimals(revenuePercentageChange));
            response.setTotalOrders(currentMonthOrders);
            response.setOrdersChangePercent(roundToTwoDecimals(ordersPercentageChange));
            return response;
        } catch ( BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve monthly stats: " + e.getMessage());
        }
    }

    private double calculatePercentageChange(double current, double previous) {
        if (previous == 0) {
            return current == 0 ? 0.0 : 100.0;
        }
        return ((current - previous) / previous) * 100;
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100) / 100.0;
    }


}
