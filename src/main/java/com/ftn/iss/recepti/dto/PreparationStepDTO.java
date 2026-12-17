package com.ftn.iss.recepti.dto;

import com.ftn.iss.recepti.model.PreparationType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreparationStepDTO {

    private Long id;

    @NotNull(message = "Redni broj koraka je obavezan.")
    @Min(value = 1, message = "Redni broj koraka mora biti najmanje 1.")
    private Integer stepOrder;

    @NotBlank(message = "Naslov koraka je obavezan.")
    private String title;

    @NotBlank(message = "Opis koraka je obavezan.")
    private String description;

    @Builder.Default
    private List<String> imageUrls = new ArrayList<>();

    @NotNull(message = "Tip pripreme je obavezan.")
    private PreparationType preparationType;

    private Integer durationMinutes;
}