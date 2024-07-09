package com.yx.cafe.service;

import com.yx.cafe.exception.DatabaseException;
import com.yx.cafe.model.Category;
import com.yx.cafe.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<Category> getAllCategories() {
        try {
            return categoryRepository.findAll();
        } catch (Exception e) {
            throw new DatabaseException("Error fetching categories from database: " + e.getMessage());
        }
    }
}
