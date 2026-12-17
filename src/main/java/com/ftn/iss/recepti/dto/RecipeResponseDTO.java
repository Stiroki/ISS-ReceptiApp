package com.ftn.iss.recepti.dto;

import com.ftn.iss.recepti.model.Allergen;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipeResponseDTO {

    private Long id;
    private String title;
    private String story;
    private String mealType;
    private String dishType;
    private String dietType;
    private Integer defaultPortions;
    private Integer totalDurationMinutes;
    private String mainImageUrl;
    private List<String> additionalImages;
    private String videoUrl;

    private String country;
    private String region;
    private String city;
    private Double originLatitude;
    private Double originLongitude;

    private Long authorId;
    private String authorUsername;
    private String authorRegion;

    private double averageRating;
    private int ratingsCount;
    private LocalDateTime createdAt;

    private Set<Allergen> allergens;
    private List<RecipeIngredientDTO> ingredients;
    private List<PreparationStepDTO> steps;
}