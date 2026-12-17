package com.ftn.iss.recepti.dto;

import com.ftn.iss.recepti.model.ReportStatus;
import com.ftn.iss.recepti.model.ReportTargetType;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportDTO {
    private Long id;
    private ReportTargetType targetType;
    private Long targetId;
    private String reason;
    private Long reporterId;
    private String reporterUsername;
    private ReportStatus status;
    private String rejectionReason;
    private LocalDateTime createdAt;
}