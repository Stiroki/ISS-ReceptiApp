package com.ftn.iss.recepti.dto;

import com.ftn.iss.recepti.model.IngredientType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipeIngredientDTO {

    private Long id;

    @NotNull(message = "ID namirnice je obavezan.")
    private Long ingredientId;

    private String ingredientName;
    private String categoryName;
    private IngredientType ingredientType;
    private String brandName;
    private Set<String> allergens;

    @Positive(message = "Količina mora biti pozitivan broj.")
    private Double quantity;

    @NotBlank(message = "Merna jedinica je obavezna.")
    private String unit;
}