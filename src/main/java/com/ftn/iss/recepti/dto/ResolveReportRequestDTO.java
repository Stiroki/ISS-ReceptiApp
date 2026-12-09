package com.ftn.iss.recepti.dto;

import com.ftn.iss.recepti.model.ReportStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResolveReportRequestDTO {

    @NotNull(message = "Novi status prijave je obavezan (PRIHVACENA ili ODBIJENA).")
    private ReportStatus status;

    private String rejectionReason;
}