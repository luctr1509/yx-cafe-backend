package com.yx.cafe.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "drinks")
public class Drink {
    @Id
    private String id;
    private String name;
    @Indexed(unique = true)
    private String slug;
    private String description;
    @DBRef
    private Category category;
    private String imageUrl;
    private List<DrinkVariant> variants;
    @Transient
    private Integer soldAmount; // Holds the sold amount temporarily for response
}
