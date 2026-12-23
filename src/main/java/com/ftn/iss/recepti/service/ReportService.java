package com.ftn.iss.recepti.service;

import com.ftn.iss.recepti.dto.ReportDTOs.CreateReportRequest;
import com.ftn.iss.recepti.dto.ReportDTOs.ReportResponse;
import com.ftn.iss.recepti.exception.BadRequestException;
import com.ftn.iss.recepti.exception.ResourceNotFoundException;
import com.ftn.iss.recepti.model.*;
import com.ftn.iss.recepti.repository.RecipeRepository;
import com.ftn.iss.recepti.repository.ReportRepository;
import com.ftn.iss.recepti.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class ReportService {

    private final ReportRepository reportRepo;
    private final UserRepository userRepo;
    private final RecipeRepository recipeRepo;

    public ReportService(ReportRepository reportRepo, UserRepository userRepo, RecipeRepository recipeRepo) {
        this.reportRepo = reportRepo;
        this.userRepo = userRepo;
        this.recipeRepo = recipeRepo;
    }

    public ReportResponse createReport(CreateReportRequest req) {
        if (req.reason() == null || req.reason().trim().isEmpty()) {
            throw new BadRequestException("Razlog prijave ne sme biti prazan.");
        }

        User reporter = resolveReporter(req.reporterId());
        String preview = validateTargetAndBuildPreview(req.targetType(), req.targetId());

        Report report = new Report();
        report.setReporter(reporter);
        report.setTargetType(req.targetType());
        report.setTargetId(req.targetId());
        report.setTargetTitleOrPreview(preview);
        report.setReason(req.reason().trim());
        report.setStatus(ReportStatus.NOVA);
        report.setCreatedAt(LocalDateTime.now());

        return toReportResponse(reportRepo.save(report));
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> getMyReports(Long userId) {
        User user = resolveReporter(userId);
        return reportRepo.findByReporterIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(this::toReportResponse)
                .toList();
    }

    public ReportResponse withdrawReport(Long reportId, Long userId) {
        Report report = reportRepo.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Prijava sa ID " + reportId + " nije pronađena."));

        User caller = resolveReporter(userId);
        if (!Objects.equals(report.getReporter().getId(), caller.getId())) {
            throw new AccessDeniedException("Možete povući isključivo sopstvenu prijavu.");
        }

        if (report.getStatus() != ReportStatus.NOVA) {
            throw new BadRequestException("Moguće je povući isključivo prijavu u statusu NOVA.");
        }

        report.setStatus(ReportStatus.POVUCENA);
        return toReportResponse(reportRepo.save(report));
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> getAllReports(ReportStatus status) {
        List<Report> list = (status == null)
                ? reportRepo.findAllByOrderByCreatedAtDesc()
                : reportRepo.findByStatusOrderByCreatedAtDesc(status);
        return list.stream().map(this::toReportResponse).toList();
    }

    public ReportResponse acceptReport(Long reportId) {
        Report report = reportRepo.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Prijava sa ID " + reportId + " nije pronađena."));

        if (report.getStatus() != ReportStatus.NOVA) {
            throw new BadRequestException("Ova prijava je već obrađena.");
        }

        removeReportedContent(report);
        report.setStatus(ReportStatus.PRIHVACENA);
        return toReportResponse(reportRepo.save(report));
    }

    public ReportResponse rejectReport(Long reportId, String rejectionReason) {
        if (rejectionReason == null || rejectionReason.trim().isEmpty()) {
            throw new BadRequestException("Obrazloženje odbijanja prijave je obavezno.");
        }

        Report report = reportRepo.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Prijava sa ID " + reportId + " nije pronađena."));

        if (report.getStatus() != ReportStatus.NOVA) {
            throw new BadRequestException("Ova prijava je već obrađena.");
        }

        report.setStatus(ReportStatus.ODBIJENA);
        report.setRejectionReason(rejectionReason.trim());
        return toReportResponse(reportRepo.save(report));
    }

    private String validateTargetAndBuildPreview(ReportTargetType targetType, Long targetId) {
        if (targetId == null || targetId <= 0) {
            throw new BadRequestException("ID prijavljenog sadržaja nije ispravan.");
        }
        if (targetType == ReportTargetType.RECIPE || targetType == ReportTargetType.IMAGE) {
            Recipe recipe = recipeRepo.findById(targetId)
                    .orElseThrow(() -> new ResourceNotFoundException("Prijavljeni recept sa ID " + targetId + " ne postoji."));
            return (targetType == ReportTargetType.IMAGE ? "Slika recepta: " : "Recept: ") + recipe.getTitle();
        }
        return "Komentar #" + targetId;
    }

    private void removeReportedContent(Report report) {
        if (report.getTargetType() == ReportTargetType.RECIPE) {
            recipeRepo.findById(report.getTargetId()).ifPresent(recipeRepo::delete);
        } else if (report.getTargetType() == ReportTargetType.IMAGE) {
            recipeRepo.findById(report.getTargetId()).ifPresent(recipe -> {
                if (!recipe.getAdditionalImages().isEmpty()) {
                    recipe.getAdditionalImages().remove(recipe.getAdditionalImages().size() - 1);
                } else {
                    recipe.setMainImageUrl(null);
                }
                recipeRepo.save(recipe);
            });
        }
    }

    private User resolveReporter(Long explicitUserId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return userRepo.findByUsername(auth.getName())
                    .orElseThrow(() -> new ResourceNotFoundException("Korisnik '" + auth.getName() + "' nije pronađen."));
        }
        if (explicitUserId != null) {
            return userRepo.findById(explicitUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("Korisnik sa ID " + explicitUserId + " nije pronađen."));
        }
        return userRepo.findByUsername("marko_kuvar")
                .orElseGet(() -> userRepo.findAll().stream().findFirst()
                        .orElseThrow(() -> new ResourceNotFoundException("Nema registrovanih korisnika.")));
    }

    public ReportResponse toReportResponse(Report r) {
        return new ReportResponse(
                r.getId(),
                r.getReporter().getId(),
                r.getReporter().getUsername(),
                r.getTargetType(),
                r.getTargetId(),
                r.getTargetTitleOrPreview(),
                r.getReason(),
                r.getStatus(),
                r.getRejectionReason(),
                r.getCreatedAt()
        );
    }
}