package com.ftn.iss.recepti.controller;

import com.ftn.iss.recepti.dto.ReportDTOs.*;
import com.ftn.iss.recepti.exception.BadRequestException;
import com.ftn.iss.recepti.model.ReportStatus;
import com.ftn.iss.recepti.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public ResponseEntity<List<ReportResponse>> getAllReports(@RequestParam(required = false) ReportStatus status) {
        return ResponseEntity.ok(reportService.getAllReports(status));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<ReportResponse> acceptReport(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.acceptReport(id));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ReportResponse> rejectReport(
            @PathVariable Long id,
            @Valid @RequestBody RejectReportRequest req) {
        return ResponseEntity.ok(reportService.rejectReport(id, req.rejectionReason()));
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<ReportResponse> resolveReport(
            @PathVariable Long id,
            @Valid @RequestBody ResolveReportRequest req) {
        if (req.status() == ReportStatus.PRIHVACENA) {
            return ResponseEntity.ok(reportService.acceptReport(id));
        }
        if (req.status() == ReportStatus.ODBIJENA) {
            return ResponseEntity.ok(reportService.rejectReport(id, req.rejectionReason()));
        }
        throw new BadRequestException("Status moderacije mora biti PRIHVACENA ili ODBIJENA.");
    }
}