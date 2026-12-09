package com.ftn.iss.recepti.controller;

import com.ftn.iss.recepti.dto.CreateReportRequestDTO;
import com.ftn.iss.recepti.dto.ReportDTO;
import com.ftn.iss.recepti.dto.ResolveReportRequestDTO;
import com.ftn.iss.recepti.model.ReportStatus;
import com.ftn.iss.recepti.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public ReportDTO createReport(@Valid @RequestBody CreateReportRequestDTO request) {
        return reportService.createReport(request);
    }

    @GetMapping("/reports/my")
    public List<ReportDTO> getMyReports() {
        return reportService.getMyReports();
    }

    @PutMapping("/reports/{id}/withdraw")
    public ReportDTO withdrawReport(@PathVariable Long id) {
        return reportService.withdrawReport(id);
    }

    @GetMapping("/admin/reports")
    public List<ReportDTO> getAllReports(
            @RequestParam(required = false) ReportStatus status) {
        return reportService.getAllReports(status);
    }

    @PutMapping("/admin/reports/{id}/resolve")
    public ReportDTO resolveReport(
            @PathVariable Long id,
            @Valid @RequestBody ResolveReportRequestDTO request) {
        return reportService.resolveReport(id, request);
    }
}