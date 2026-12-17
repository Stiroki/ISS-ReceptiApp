package com.ftn.iss.recepti.controller;

import com.ftn.iss.recepti.dto.ReportDTOs.CreateReportRequest;
import com.ftn.iss.recepti.dto.ReportDTOs.ReportResponse;
import com.ftn.iss.recepti.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<ReportResponse> createReport(@Valid @RequestBody CreateReportRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reportService.createReport(req));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ReportResponse>> getMyReports(@RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(reportService.getMyReports(userId));
    }

    @PutMapping("/{id}/withdraw")
    public ResponseEntity<ReportResponse> withdrawReport(
            @PathVariable Long id,
            @RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(reportService.withdrawReport(id, userId));
    }
}