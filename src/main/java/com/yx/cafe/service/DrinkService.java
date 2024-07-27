package com.yx.cafe.service;

import com.yx.cafe.dto.request.DrinkCreateRequest;
import com.yx.cafe.dto.request.DrinkUpdateRequest;
import com.yx.cafe.dto.response.SuccessResponse;
import com.yx.cafe.exception.BusinessException;
import com.yx.cafe.exception.DatabaseException;
import com.yx.cafe.exception.NotFoundException;
import com.yx.cafe.exception.ValidationException;
import com.yx.cafe.model.Category;
import com.yx.cafe.model.Drink;
import com.yx.cafe.model.Order;
import com.yx.cafe.model.OrderItem;
import com.yx.cafe.repository.CategoryRepository;
import com.yx.cafe.repository.DrinkRepository;
import com.yx.cafe.repository.OrderRepository;
import com.yx.cafe.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DrinkService {

    private final DrinkRepository drinkRepository;
    private final CategoryRepository categoryRepository;
    private final OrderRepository orderRepository;

    public List<Drink> getAllDrinks() {
        try {
            return drinkRepository.findAll();
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve drinks: " + e.getMessage());
        }
    }

    public List<Drink> getDrinksByCategory(String categoryId) {
        try {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new NotFoundException("Category not found with id: " + categoryId));
            return drinkRepository.findByCategory(category);
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve drinks by category: " + e.getMessage());
        }
    }

    public SuccessResponse createDrink(DrinkCreateRequest request) {
        try {
            // Validate request
            if (request.getVariants() == null || request.getVariants().isEmpty()) {
                throw new ValidationException("At least one drink variant is required");
            }

            // Create a new drink
            Drink drink = new Drink();
            drink.setName(request.getName());
            drink.setDescription(request.getDescription());
            drink.setImageUrl(request.getImageUrl());
            drink.setVariants(request.getVariants());

            // Set category
            Category category = categoryRepository.findById(request.getCategory().getId())
                    .orElseThrow(() -> new NotFoundException("Category not found"));
            drink.setCategory(category);

            // Generate unique slug
            String baseSlug = SlugUtil.generateSlug(request.getName());
            drink.setSlug(generateUniqueSlug(baseSlug));

            drinkRepository.save(drink);
            return new SuccessResponse("Drink created successfully");

        } catch (ValidationException | NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to create drink: " + e.getMessage());
        }
    }

    public SuccessResponse updateDrink(String id, DrinkUpdateRequest request) {
        try {
            // Validate request
            if (request.getVariants() == null || request.getVariants().isEmpty()) {
                throw new ValidationException("At least one drink variant is required");
            }

            Drink existingDrink = drinkRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Drink not found with id: " + id));

            // Update fields
            existingDrink.setName(request.getName());
            existingDrink.setDescription(request.getDescription());
            existingDrink.setImageUrl(request.getImageUrl());
            existingDrink.setVariants(request.getVariants());

            // Update category if changed
            if (!existingDrink.getCategory().getId().equals(request.getCategory().getId())) {
                Category category = categoryRepository.findById(request.getCategory().getId())
                        .orElseThrow(() -> new NotFoundException("Category not found"));
                existingDrink.setCategory(category);
            }

            // Update slug if name changed
            if (!existingDrink.getName().equals(request.getName())) {
                String baseSlug = SlugUtil.generateSlug(request.getName());
                existingDrink.setSlug(generateUniqueSlug(baseSlug));
            }

            drinkRepository.save(existingDrink);
            return new SuccessResponse("Drink updated successfully");

        } catch (ValidationException | NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to update drink: " + e.getMessage());
        }
    }

    private String generateUniqueSlug(String baseSlug) {
        try {
            String slugToCheck = baseSlug;
            int counter = 1;

            while (drinkRepository.findBySlug(slugToCheck).isPresent()) {
                slugToCheck = baseSlug + "-" + counter;
                counter++;
            }

            return slugToCheck;
        } catch (Exception e) {
            throw new BusinessException("Failed to generate unique slug: " + e.getMessage());
        }
    }

    public SuccessResponse deleteDrink(String slug) {
        try {
            if (!drinkRepository.existsBySlug(slug)) {
                throw new NotFoundException("Drink not found with slug: " + slug);
            }

            drinkRepository.deleteBySlug(slug);
            return new SuccessResponse("Drink deleted successfully.");
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to delete drink: " + e.getMessage());
        }
    }

    public Drink getDrinkBySlug(String slug) {
        try {
            return drinkRepository.findBySlug(slug)
                    .orElseThrow(() -> new NotFoundException("Drink not found with slug: " + slug));
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve drink: " + e.getMessage());
        }
    }

    public List<Drink> getRecentlyAddedDrinks() {
        try {
            return drinkRepository.findTop5ByOrderByIdDesc(); // Assuming the repository method exists
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve recently added drinks: " + e.getMessage());
        }
    }

    public List<Drink> getBestSellerDrinks() {
        try {
            // Retrieve all orders and calculate drink sold amounts
            List<Order> orders = orderRepository.findAll(); // Assuming `orderRepository` is injected

            Map<String, Integer> drinkSalesMap = new HashMap<>();
            for (Order order : orders) {
                for (OrderItem item : order.getItems()) {
                    drinkSalesMap.put(
                            item.getDrinkId(),
                            drinkSalesMap.getOrDefault(item.getDrinkId(), 0) + item.getQuantity()
                    );
                }
            }

            // Sort drinks by sold amount in descending order
            List<Map.Entry<String, Integer>> sortedSales = drinkSalesMap.entrySet()
                    .stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .limit(5)
                    .toList();

            // Fetch the top 5 drinks with their sold amounts
            List<Drink> bestSellerDrinks = sortedSales.stream()
                    .map(entry -> {
                        Drink drink = drinkRepository.findById(entry.getKey())
                                .orElseThrow(() -> new NotFoundException("Drink not found with ID: " + entry.getKey()));
                        drink.setSoldAmount(entry.getValue()); // Assuming `soldAmount` is added in the `Drink` model
                        return drink;
                    })
                    .toList();

            return bestSellerDrinks;

        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve best-seller drinks: " + e.getMessage());
        }
    }
}
