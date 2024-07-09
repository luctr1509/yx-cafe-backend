package com.yx.cafe.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem {

    private String drinkId;
    private String drinkName; // Drink name (for convenience)

    private DrinkVariant selectedVariant;

    private int quantity;
}