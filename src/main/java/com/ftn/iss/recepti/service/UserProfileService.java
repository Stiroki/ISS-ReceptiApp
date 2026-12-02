package com.ftn.iss.recepti.service;

import com.ftn.iss.recepti.dto.ProfileDTOs.UpdateProfileRequest;
import com.ftn.iss.recepti.dto.ProfileDTOs.UserProfileResponse;
import com.ftn.iss.recepti.exception.ResourceNotFoundException;
import com.ftn.iss.recepti.model.User;
import com.ftn.iss.recepti.repository.RecipeRepository;
import com.ftn.iss.recepti.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserProfileService {

    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;
    private final FileStorageService fileStorageService;

    public UserProfileService(UserRepository userRepository,
                              RecipeRepository recipeRepository,
                              FileStorageService fileStorageService) {
        this.userRepository = userRepository;
        this.recipeRepository = recipeRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfileByUsername(String username) {
        User user = findUserByUsername(username);
        return mapToResponse(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(String username, String authenticatedUsername, UpdateProfileRequest req) {
        verifyOwnership(username, authenticatedUsername);
        return applyProfileUpdate(username, req);
    }

    @Transactional
    public UserProfileResponse updateOwnProfile(String authenticatedUsername, UpdateProfileRequest req) {
        verifyAuthenticated(authenticatedUsername);
        return applyProfileUpdate(authenticatedUsername, req);
    }

    @Transactional
    public UserProfileResponse uploadAvatar(String username, String authenticatedUsername, MultipartFile file) {
        verifyOwnership(username, authenticatedUsername);
        return applyAvatarUpload(username, file);
    }

    @Transactional
    public UserProfileResponse uploadOwnAvatar(String authenticatedUsername, MultipartFile file) {
        verifyAuthenticated(authenticatedUsername);
        return applyAvatarUpload(authenticatedUsername, file);
    }

    private UserProfileResponse applyProfileUpdate(String username, UpdateProfileRequest req) {
        User user = findUserByUsername(username);
        if (req.region() != null) {
            user.setRegion(req.region());
        }
        if (req.bio() != null) {
            user.setBio(req.bio());
        }
        if (req.profileImageUrl() != null && !req.profileImageUrl().isBlank()) {
            user.setProfileImageUrl(req.profileImageUrl());
        }
        return mapToResponse(userRepository.save(user));
    }

    private UserProfileResponse applyAvatarUpload(String username, MultipartFile file) {
        User user = findUserByUsername(username);
        String imageUrl = fileStorageService.storeImage(file);
        user.setProfileImageUrl(imageUrl);
        return mapToResponse(userRepository.save(user));
    }

    public void verifyOwnership(String targetUsername, String authenticatedUsername) {
        verifyAuthenticated(authenticatedUsername);
        if (!authenticatedUsername.equals(targetUsername)) {
            throw new AccessDeniedException("Nemate dozvolu za izmenu tuđeg profila.");
        }
    }

    private void verifyAuthenticated(String authenticatedUsername) {
        if (authenticatedUsername == null || authenticatedUsername.isBlank()) {
            throw new AccessDeniedException("Morate biti prijavljeni.");
        }
    }

    private User findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Korisnik '" + username + "' nije pronađen."));
    }

    private UserProfileResponse mapToResponse(User user) {
        long recipesCount = recipeRepository.countByAuthor(user);
        String roleName = user.getRole() != null ? user.getRole().name() : "USER";
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                roleName,
                user.getProfileImageUrl(),
                user.getRegion(),
                user.getBio(),
                recipesCount
        );
    }
}