package com.ftn.iss.recepti.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ftn.iss.recepti.model.IngredientCategory;
import com.ftn.iss.recepti.model.IngredientType;
import com.ftn.iss.recepti.model.PreparationType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class RecipeDTOs {

    public record CatalogItemDTO(Long id, String name, String group) {}

    public record AllergenDTO(Long id, String name) {}

    public record IngredientDTO(
            Long id,
            String name,
            IngredientType type,
            @JsonProperty("isBranded") boolean branded,
            String brand,
            String brandName,
            String defaultUnit,
            IngredientCategory category,
            List<AllergenDTO> allergens
    ) {}

    public record RecipeIngredientRequest(
            @NotNull(message = "ID namirnice je obavezan.") Long ingredientId,
            @Positive(message = "Količina mora biti pozitivan broj.") Double quantity,
            String unit,
            @JsonProperty("isOptional") boolean isOptional
    ) {}

    public record RecipeIngredientResponse(
            Long id,
            Long ingredientId,
            IngredientDTO ingredient,
            Double quantity,
            Double amount,
            String unit,
            @JsonProperty("isOptional") boolean isOptional
    ) {}

    public record PreparationStepDTO(
            Long id,
            Integer stepOrder,
            @NotBlank(message = "Naslov koraka pripreme je obavezan.") String title,
            @NotBlank(message = "Opis koraka pripreme je obavezan.") String description,
            List<String> imageUrls,
            @NotNull(message = "Tip pripreme koraka je obavezan.") PreparationType preparationType,
            Integer durationMinutes
    ) {}

    public record RecipeRequest(
            Long authorId,
            @NotBlank(message = "Naziv recepta je obavezan.") String title,
            String story,
            @NotBlank(message = "Tip obroka je obavezan.") String mealType,
            @NotBlank(message = "Tip jela je obavezan.") String dishType,
            @NotBlank(message = "Tip ishrane je obavezan.") String dietType,
            @NotNull(message = "Broj porcija je obavezan.")
            @Min(value = 1, message = "Broj porcija mora biti najmanje 1.") Integer defaultPortions,
            @NotNull(message = "Ukupno vreme pripreme je obavezno.")
            @Min(value = 1, message = "Ukupno vreme pripreme mora biti najmanje 1 minut.") Integer totalDurationMinutes,
            String mainImageUrl,
            List<String> additionalImages,
            String videoUrl,
            String country,
            String region,
            String city,
            Double originLatitude,
            Double originLongitude,
            @Valid @NotEmpty(message = "Recept mora sadržati barem jedan sastojak.")
            List<RecipeIngredientRequest> ingredients,
            @Valid @NotEmpty(message = "Recept mora sadržati barem jedan korak pripreme.")
            List<PreparationStepDTO> steps
    ) {}

    public record RecipeResponse(
            Long id,
            String title,
            String story,
            String mealType,
            String dishType,
            String dietType,
            Integer defaultPortions,
            Integer totalDurationMinutes,
            String mainImageUrl,
            List<String> additionalImages,
            String videoUrl,
            String country,
            String region,
            String city,
            Double originLatitude,
            Double originLongitude,
            Double averageRating,
            Integer ratingsCount,
            LocalDateTime createdAt,
            Long authorId,
            String authorUsername,
            List<RecipeIngredientResponse> ingredients,
            List<RecipeIngredientResponse> recipeIngredients,
            List<PreparationStepDTO> steps,
            Set<AllergenDTO> allergens
    ) {}

    public record FileUploadResponse(String url) {}
}