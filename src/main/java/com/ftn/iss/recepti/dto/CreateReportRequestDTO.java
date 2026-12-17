package com.ftn.iss.recepti.dto;

import com.ftn.iss.recepti.model.ReportTargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateReportRequestDTO {

    @NotNull(message = "Tip prijavljenog sadržaja je obavezan (RECIPE, COMMENT, IMAGE).")
    private ReportTargetType targetType;

    @NotNull(message = "ID prijavljenog sadržaja je obavezan.")
    private Long targetId;

    @NotBlank(message = "Razlog prijave je obavezan.")
    private String reason;
}