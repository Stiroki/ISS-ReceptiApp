package com.ftn.iss.recepti.controller;

import com.ftn.iss.recepti.dto.RecipeDTOs.FileUploadResponse;
import com.ftn.iss.recepti.service.FileStorageService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class UploadController {

    private final FileStorageService fileStorageService;

    public UploadController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping(value = {"/uploads", "/recipes/upload"}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileUploadResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        String url = fileStorageService.storeMedia(file);
        return ResponseEntity.ok(new FileUploadResponse(url));
    }
}