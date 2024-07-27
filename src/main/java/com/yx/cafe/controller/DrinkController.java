package com.yx.cafe.controller;

import com.yx.cafe.dto.request.DrinkCreateRequest;
import com.yx.cafe.dto.request.DrinkUpdateRequest;
import com.yx.cafe.dto.response.SuccessResponse;
import com.yx.cafe.model.Drink;
import com.yx.cafe.service.DrinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drinks")
@RequiredArgsConstructor
public class DrinkController {

    private final DrinkService drinkService;

    @GetMapping
    public ResponseEntity<List<Drink>> getAllDrinks() {
        return ResponseEntity.ok(drinkService.getAllDrinks());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<Drink> getDrinkBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(drinkService.getDrinkBySlug(slug));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Drink>> getDrinksByCategory(@PathVariable String categoryId) {
        return ResponseEntity.ok(drinkService.getDrinksByCategory(categoryId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SuccessResponse> createDrink(@Valid
                                                       @RequestBody DrinkCreateRequest request) {
        return ResponseEntity.ok(drinkService.createDrink(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SuccessResponse> updateDrink(@PathVariable String id,
                                                       @Valid @RequestBody DrinkUpdateRequest request) {
        return ResponseEntity.ok(drinkService.updateDrink(id, request));
    }

    @DeleteMapping("/{slug}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SuccessResponse> deleteDrink(@PathVariable String slug) {
        return ResponseEntity.ok(drinkService.deleteDrink(slug));
    }

    @GetMapping("/recent-added")
    public ResponseEntity<List<Drink>> getRecentlyAddedDrinks() {
        return ResponseEntity.ok(drinkService.getRecentlyAddedDrinks());
    }

    @GetMapping("/best-seller")
    public ResponseEntity<List<Drink>> getBestSellerDrinks() {
        return ResponseEntity.ok(drinkService.getBestSellerDrinks());
    }
}
