package com.ftn.iss.recepti.controller;

import com.ftn.iss.recepti.dto.RecipeDTOs.AllergenDTO;
import com.ftn.iss.recepti.dto.RecipeDTOs.CatalogItemDTO;
import com.ftn.iss.recepti.dto.RecipeDTOs.IngredientDTO;
import com.ftn.iss.recepti.model.*;
import com.ftn.iss.recepti.service.RecipeManagementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/catalog", "/api/catalogs"})
public class CatalogController {

    private final RecipeManagementService recipeService;

    public CatalogController(RecipeManagementService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping("/ingredients")
    public List<IngredientDTO> getIngredients() {
        return recipeService.getAllIngredients();
    }

    @GetMapping("/allergens")
    public List<AllergenDTO> getAllergens() {
        return recipeService.getAllAllergens();
    }

    @GetMapping("/categories")
    public List<IngredientCategory> getCategories() {
        return recipeService.getAllCategories();
    }

    @GetMapping("/recipe-types")
    public List<CatalogItemDTO> getRecipeTypes() {
        return recipeService.getAllRecipeTypes();
    }

    @GetMapping("/meal-types")
    public List<MealType> getMealTypes() {
        return recipeService.getAllMealTypes();
    }

    @GetMapping("/dish-types")
    public List<DishType> getDishTypes() {
        return recipeService.getAllDishTypes();
    }

    @GetMapping("/diet-types")
    public List<DietType> getDietTypes() {
        return recipeService.getAllDietTypes();
    }
}