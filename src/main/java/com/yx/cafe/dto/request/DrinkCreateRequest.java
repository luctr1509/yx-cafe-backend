package com.yx.cafe.dto.request;

import com.yx.cafe.model.Category;
import com.yx.cafe.model.DrinkVariant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DrinkCreateRequest {
    @NotBlank(message = "Drink name is required")
    private String name;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Category is required")
    private Category category;

    @NotBlank(message = "Drink image is required")
    private String imageUrl;

    @NotNull(message = "Drink variants are required")
    private List<DrinkVariant> variants;
}

