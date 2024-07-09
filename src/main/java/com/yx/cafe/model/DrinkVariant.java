package com.yx.cafe.model;

import com.yx.cafe.enums.DrinkSize;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DrinkVariant {
    private DrinkSize size;
    private double price;
}