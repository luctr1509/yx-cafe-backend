package com.yx.cafe.repository;

import com.yx.cafe.model.Category;
import com.yx.cafe.model.Drink;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface DrinkRepository extends MongoRepository<Drink, String> {
    Optional<Drink> findBySlug(String slug);
    boolean existsBySlug(String slug);
    void deleteBySlug(String slug);
    List<Drink> findByCategory(Category category);
    List<Drink> findTop5ByOrderByIdDesc();
}
