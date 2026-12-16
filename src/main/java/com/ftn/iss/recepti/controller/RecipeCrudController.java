package com.ftn.iss.recepti.controller;

import com.ftn.iss.recepti.dto.RecipeDTOs.RecipeRequest;
import com.ftn.iss.recepti.dto.RecipeDTOs.RecipeResponse;
import com.ftn.iss.recepti.service.RecipeManagementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RecipeCrudController {

    private final RecipeManagementService recipeService;

    public RecipeCrudController(RecipeManagementService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping("/users/{userId}/recipes")
    public ResponseEntity<List<RecipeResponse>> getRecipesByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(recipeService.getRecipesByUserId(userId));
    }

    @GetMapping("/recipes/{id}")
    public ResponseEntity<RecipeResponse> getRecipeById(@PathVariable Long id) {
        return ResponseEntity.ok(recipeService.getRecipeById(id));
    }

    @PostMapping("/recipes")
    public ResponseEntity<RecipeResponse> createRecipe(@Valid @RequestBody RecipeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recipeService.createRecipe(req));
    }

    @PutMapping("/recipes/{id}")
    public ResponseEntity<RecipeResponse> updateRecipe(
            @PathVariable Long id,
            @Valid @RequestBody RecipeRequest req) {
        return ResponseEntity.ok(recipeService.updateRecipe(id, req));
    }

    @DeleteMapping("/recipes/{id}")
    public ResponseEntity<Void> deleteRecipe(
            @PathVariable Long id,
            @RequestParam(required = false) Long authorId) {
        recipeService.deleteRecipe(id, authorId);
        return ResponseEntity.noContent().build();
    }
}