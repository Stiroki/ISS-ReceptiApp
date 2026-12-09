package com.ftn.iss.recepti.service;

import com.ftn.iss.recepti.dto.CreateReportRequestDTO;
import com.ftn.iss.recepti.dto.ReportDTO;
import com.ftn.iss.recepti.dto.ResolveReportRequestDTO;
import com.ftn.iss.recepti.exception.BadRequestException;
import com.ftn.iss.recepti.exception.ForbiddenOperationException;
import com.ftn.iss.recepti.exception.ResourceNotFoundException;
import com.ftn.iss.recepti.model.*;
import com.ftn.iss.recepti.repository.RecipeRepository;
import com.ftn.iss.recepti.repository.ReportRepository;
import com.ftn.iss.recepti.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    @Transactional
    public ReportDTO createReport(CreateReportRequestDTO request) {
        User currentUser = getCurrentAuthenticatedUser();
        verifyTargetExists(request.getTargetType(), request.getTargetId());

        Report report = Report.builder()
                .targetType(request.getTargetType())
                .targetId(request.getTargetId())
                .reason(request.getReason().trim())
                .reporter(currentUser)
                .status(ReportStatus.NOVA)
                .createdAt(LocalDateTime.now())
                .build();

        return toDTO(reportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public List<ReportDTO> getMyReports() {
        User currentUser = getCurrentAuthenticatedUser();
        return reportRepository.findByReporterIdOrderByCreatedAtDesc(currentUser.getId()).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public ReportDTO withdrawReport(Long id) {
        User currentUser = getCurrentAuthenticatedUser();
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prijava sa ID-jem " + id + " nije pronađena."));

        if (!report.getReporter().getId().equals(currentUser.getId())) {
            throw new ForbiddenOperationException("Možete povući isključivo sopstvenu prijavu.");
        }

        if (report.getStatus() != ReportStatus.NOVA) {
            throw new BadRequestException("Prijavu je moguće povući isključivo dok je u statusu NOVA.");
        }

        report.setStatus(ReportStatus.POVUCENA);
        return toDTO(reportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public List<ReportDTO> getAllReports(ReportStatus status) {
        List<Report> reports = (status != null)
                ? reportRepository.findByStatusOrderByCreatedAtDesc(status)
                : reportRepository.findAllByOrderByCreatedAtDesc();

        return reports.stream().map(this::toDTO).toList();
    }

    @Transactional
    public ReportDTO resolveReport(Long id, ResolveReportRequestDTO request) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prijava sa ID-jem " + id + " nije pronađena."));

        ReportStatus targetStatus = request.getStatus();
        if (targetStatus != ReportStatus.PRIHVACENA && targetStatus != ReportStatus.ODBIJENA) {
            throw new BadRequestException("Administrator može postaviti status isključivo na PRIHVACENA ili ODBIJENA.");
        }

        if (targetStatus == ReportStatus.ODBIJENA) {
            if (request.getRejectionReason() == null || request.getRejectionReason().isBlank()) {
                throw new BadRequestException("Razlog odbijanja (rejectionReason) je obavezan kada se prijava odbija.");
            }
            report.setStatus(ReportStatus.ODBIJENA);
            report.setRejectionReason(request.getRejectionReason().trim());
        } else {
            report.setStatus(ReportStatus.PRIHVACENA);
            report.setRejectionReason(null);
            removeOrHideReportedContent(report.getTargetType(), report.getTargetId());
        }

        return toDTO(reportRepository.save(report));
    }

    private void verifyTargetExists(ReportTargetType targetType, Long targetId) {
        if (targetId == null || targetId <= 0) {
            throw new BadRequestException("Nevalidan ID prijavljenog sadržaja.");
        }

        switch (targetType) {
            case RECIPE, IMAGE -> {
                if (!recipeRepository.existsById(targetId)) {
                    throw new ResourceNotFoundException(
                            "Ciljni sadržaj (" + targetType + ") sa ID-jem " + targetId + " ne postoji."
                    );
                }
            }
            case COMMENT -> {
                // Kada se u narednom sprintu uvede CommentRepository, ovde dodati commentRepository.existsById(targetId)
            }
        }
    }

    private void removeOrHideReportedContent(ReportTargetType targetType, Long targetId) {
        switch (targetType) {
            case RECIPE -> recipeRepository.findById(targetId).ifPresent(recipeRepository::delete);
            case IMAGE -> recipeRepository.findById(targetId).ifPresent(recipe -> {
                recipe.setMainImageUrl(null);
                recipe.getAdditionalImages().clear();
                recipeRepository.save(recipe);
            });
            case COMMENT -> {
                // Kada se uvede CommentRepository, ovde obrisati komentar po targetId
            }
        }
    }

    private ReportDTO toDTO(Report report) {
        return ReportDTO.builder()
                .id(report.getId())
                .targetType(report.getTargetType())
                .targetId(report.getTargetId())
                .reason(report.getReason())
                .reporterId(report.getReporter().getId())
                .reporterUsername(report.getReporter().getUsername())
                .status(report.getStatus())
                .rejectionReason(report.getRejectionReason())
                .createdAt(report.getCreatedAt())
                .build();
    }

    private User getCurrentAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new ForbiddenOperationException("Morate biti prijavljeni da biste izvršili ovu akciju.");
        }
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Prijavljeni korisnik nije pronađen."));
    }
}