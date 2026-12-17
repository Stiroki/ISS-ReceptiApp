package com.ftn.iss.recepti.dto;

import com.ftn.iss.recepti.model.ReportStatus;
import com.ftn.iss.recepti.model.ReportTargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class ReportDTOs {

    public record CreateReportRequest(
            Long reporterId,
            @NotNull(message = "Tip prijavljenog sadržaja je obavezan.") ReportTargetType targetType,
            @NotNull(message = "ID prijavljenog sadržaja je obavezan.") Long targetId,
            @NotBlank(message = "Razlog prijave ne sme biti prazan.") String reason
    ) {}

    public record RejectReportRequest(
            @NotBlank(message = "Obrazloženje odbijanja prijave je obavezno.") String rejectionReason
    ) {}

    public record ResolveReportRequest(
            @NotNull(message = "Status obrade prijave je obavezan.") ReportStatus status,
            String rejectionReason
    ) {}

    public record ReportResponse(
            Long id,
            Long reporterId,
            String reporterUsername,
            ReportTargetType targetType,
            Long targetId,
            String targetTitleOrPreview,
            String reason,
            ReportStatus status,
            String rejectionReason,
            LocalDateTime createdAt
    ) {}
}