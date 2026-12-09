package com.ftn.iss.recepti.controller;

import com.ftn.iss.recepti.dto.RecipeRequestDTO;
import com.ftn.iss.recepti.dto.RecipeResponseDTO;
import com.ftn.iss.recepti.service.RecipeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecipeResponseDTO createRecipe(@Valid @RequestBody RecipeRequestDTO request) {
        return recipeService.createRecipe(request);
    }

    @PutMapping("/{id}")
    public RecipeResponseDTO updateRecipe(
            @PathVariable Long id,
            @Valid @RequestBody RecipeRequestDTO request) {
        return recipeService.updateRecipe(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecipe(@PathVariable Long id) {
        recipeService.deleteRecipe(id);
    }

    @GetMapping("/{id:\\d+}")
    public RecipeResponseDTO getRecipeById(@PathVariable Long id) {
        return recipeService.getRecipeById(id);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> uploadMedia(@RequestParam("file") MultipartFile file) {
        String fileUrl = recipeService.storeMediaFile(file);
        return Map.of("url", fileUrl);
    }
}