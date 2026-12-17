package com.ftn.iss.recepti.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipeRequestDTO {

    @NotBlank(message = "Naziv recepta je obavezan.")
    private String title;

    private String story;

    @NotBlank(message = "Tip obroka je obavezan.")
    private String mealType;

    @NotBlank(message = "Tip jela je obavezan.")
    private String dishType;

    @NotBlank(message = "Tip ishrane je obavezan.")
    private String dietType;

    @NotNull(message = "Broj porcija je obavezan.")
    @Min(value = 1, message = "Broj porcija mora biti najmanje 1.")
    private Integer defaultPortions;

    @Min(value = 1, message = "Ukupno vreme pripreme mora biti najmanje 1 minut.")
    private Integer totalDurationMinutes;

    private String mainImageUrl;

    @Builder.Default
    private List<String> additionalImages = new ArrayList<>();

    private String videoUrl;

    private String country;
    private String region;
    private String city;
    private Double originLatitude;
    private Double originLongitude;

    @NotEmpty(message = "Recept mora sadržati bar jednu namirnicu.")
    @Valid
    @Builder.Default
    private List<RecipeIngredientDTO> ingredients = new ArrayList<>();

    @NotEmpty(message = "Recept mora sadržati bar jedan korak pripreme.")
    @Valid
    @Builder.Default
    private List<PreparationStepDTO> steps = new ArrayList<>();
}