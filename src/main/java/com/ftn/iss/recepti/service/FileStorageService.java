package com.ftn.iss.recepti.service;

import com.ftn.iss.recepti.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final List<String> ALLOWED_IMAGE_TYPES = List.of("image/jpeg", "image/png", "image/webp", "image/gif");
    private static final List<String> ALLOWED_MEDIA_TYPES = List.of(
            "image/jpeg", "image/png", "image/webp", "image/gif",
            "video/mp4", "video/webm", "video/quicktime"
    );
    private static final long MAX_IMAGE_SIZE_BYTES = 5 * 1024 * 1024;
    private static final long MAX_MEDIA_SIZE_BYTES = 50 * 1024 * 1024;

    private final Path uploadRoot;

    public FileStorageService(@Value("${app.upload.dir:uploads}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadRoot);
        } catch (IOException e) {
            throw new RuntimeException("Nije moguće kreirati direktorijum za fajlove.", e);
        }
    }

    public String storeImage(MultipartFile file) {
        return saveFile(file, ALLOWED_IMAGE_TYPES, MAX_IMAGE_SIZE_BYTES, "Slika ne sme biti veća od 5MB.");
    }

    public String storeMedia(MultipartFile file) {
        return saveFile(file, ALLOWED_MEDIA_TYPES, MAX_MEDIA_SIZE_BYTES, "Fajl ne sme biti veći od 50MB.");
    }

    private String saveFile(MultipartFile file, List<String> allowedTypes, long maxBytes, String sizeErrorMsg) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Fajl je obavezan.");
        }
        if (file.getSize() > maxBytes) {
            throw new BadRequestException(sizeErrorMsg);
        }
        if (file.getContentType() == null || !allowedTypes.contains(file.getContentType())) {
            throw new BadRequestException("Nepodržan format fajla: " + file.getContentType());
        }

        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "upload";
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
        String fileName = UUID.randomUUID() + ext;

        try {
            Files.copy(file.getInputStream(), uploadRoot.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            return "http://localhost:8080/uploads/" + fileName;
        } catch (IOException e) {
            throw new BadRequestException("Greška prilikom čuvanja fajla na serveru.");
        }
    }
}