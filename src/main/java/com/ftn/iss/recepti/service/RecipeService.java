package com.ftn.iss.recepti.service;

import com.ftn.iss.recepti.dto.PreparationStepDTO;
import com.ftn.iss.recepti.dto.RecipeIngredientDTO;
import com.ftn.iss.recepti.dto.RecipeRequestDTO;
import com.ftn.iss.recepti.dto.RecipeResponseDTO;
import com.ftn.iss.recepti.exception.BadRequestException;
import com.ftn.iss.recepti.exception.ForbiddenOperationException;
import com.ftn.iss.recepti.exception.ResourceNotFoundException;
import com.ftn.iss.recepti.model.*;
import com.ftn.iss.recepti.repository.IngredientRepository;
import com.ftn.iss.recepti.repository.RecipeRepository;
import com.ftn.iss.recepti.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;
    private final UserRepository userRepository;

    @Transactional
    public RecipeResponseDTO createRecipe(RecipeRequestDTO request) {
        User currentUser = getCurrentAuthenticatedUser();
        validateSteps(request.getSteps());

        Recipe recipe = new Recipe();
        recipe.setAuthor(currentUser);
        recipe.setAuthorRegion(currentUser.getRegion() != null ? currentUser.getRegion() : "");
        recipe.setCreatedAt(LocalDateTime.now());

        applyRequestToRecipe(recipe, request);

        Recipe saved = recipeRepository.save(recipe);
        return toResponseDTO(saved);
    }

    @Transactional
    public RecipeResponseDTO updateRecipe(Long id, RecipeRequestDTO request) {
        User currentUser = getCurrentAuthenticatedUser();
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recept sa ID-jem " + id + " nije pronađen."));

        if (!recipe.getAuthor().getId().equals(currentUser.getId())) {
            throw new ForbiddenOperationException("Nemate dozvolu da menjate tuđi recept.");
        }

        validateSteps(request.getSteps());
        applyRequestToRecipe(recipe, request);

        Recipe saved = recipeRepository.save(recipe);
        return toResponseDTO(saved);
    }

    @Transactional
    public void deleteRecipe(Long id) {
        User currentUser = getCurrentAuthenticatedUser();
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recept sa ID-jem " + id + " nije pronađen."));

        if (!recipe.getAuthor().getId().equals(currentUser.getId())) {
            throw new ForbiddenOperationException("Nemate dozvolu da obrišete tuđi recept.");
        }

        recipeRepository.delete(recipe);
    }

    @Transactional(readOnly = true)
    public RecipeResponseDTO getRecipeById(Long id) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recept sa ID-jem " + id + " nije pronađen."));
        return toResponseDTO(recipe);
    }

    @Transactional(readOnly = true)
    public List<RecipeResponseDTO> getRecipesByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("Korisnik sa ID-jem " + userId + " nije pronađen.");
        }
        return recipeRepository.findByAuthorIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public String storeMediaFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Fajl za otpremanje je prazan.");
        }

        try {
            Path uploadDir = Paths.get("uploads").toAbsolutePath().normalize();
            Files.createDirectories(uploadDir);

            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String storedFilename = UUID.randomUUID() + extension;

            Path targetPath = uploadDir.resolve(storedFilename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/" + storedFilename;
        } catch (IOException ex) {
            throw new RuntimeException("Greška pri čuvanju fajla na serveru.", ex);
        }
    }

    private void validateSteps(List<PreparationStepDTO> steps) {
        if (steps == null || steps.isEmpty()) {
            throw new BadRequestException("Recept mora imati bar jedan korak pripreme.");
        }

        for (PreparationStepDTO step : steps) {
            PreparationType type = step.getPreparationType();
            boolean durationOptional = (type == PreparationType.BEZ_TERMICKE_OBRADE || type == PreparationType.OSTALO);
            if (!durationOptional && (step.getDurationMinutes() == null || step.getDurationMinutes() <= 0)) {
                throw new BadRequestException(
                        "Trajanje u minutima (durationMinutes) je obavezno za tip pripreme: " + type
                );
            }
        }
    }

    private void applyRequestToRecipe(Recipe recipe, RecipeRequestDTO request) {
        recipe.setTitle(request.getTitle().trim());
        recipe.setStory(request.getStory());
        recipe.setMealType(request.getMealType());
        recipe.setDishType(request.getDishType());
        recipe.setDietType(request.getDietType());
        recipe.setDefaultPortions(request.getDefaultPortions());
        recipe.setMainImageUrl(request.getMainImageUrl());
        recipe.setAdditionalImages(request.getAdditionalImages() != null
                ? new ArrayList<>(request.getAdditionalImages())
                : new ArrayList<>());
        recipe.setVideoUrl(request.getVideoUrl());
        recipe.setCountry(request.getCountry());
        recipe.setRegion(request.getRegion());
        recipe.setCity(request.getCity());
        recipe.setOriginLatitude(request.getOriginLatitude());
        recipe.setOriginLongitude(request.getOriginLongitude());

        // Sastojci + automatska agregacija alergena iz baze
        recipe.getIngredients().clear();
        Set<Allergen> aggregatedAllergens = new HashSet<>();

        for (RecipeIngredientDTO itemDto : request.getIngredients()) {
            Ingredient ingredient = ingredientRepository.findById(itemDto.getIngredientId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Namirnica sa ID-jem " + itemDto.getIngredientId() + " nije pronađena."
                    ));

            if (ingredient.getAllergens() != null) {
                aggregatedAllergens.addAll(ingredient.getAllergens());
            }

            RecipeIngredient recipeIngredient = RecipeIngredient.builder()
                    .recipe(recipe)
                    .ingredient(ingredient)
                    .quantity(itemDto.getQuantity())
                    .unit(itemDto.getUnit())
                    .build();
            recipe.getIngredients().add(recipeIngredient);
        }

        recipe.setAllergens(aggregatedAllergens);

        // Koraci pripreme
        recipe.getSteps().clear();
        int computedMinutes = 0;

        List<PreparationStepDTO> sortedSteps = request.getSteps().stream()
                .sorted(Comparator.comparingInt(PreparationStepDTO::getStepOrder))
                .toList();

        for (PreparationStepDTO stepDto : sortedSteps) {
            if (stepDto.getDurationMinutes() != null && stepDto.getDurationMinutes() > 0) {
                computedMinutes += stepDto.getDurationMinutes();
            }

            PreparationStep step = PreparationStep.builder()
                    .recipe(recipe)
                    .stepOrder(stepDto.getStepOrder())
                    .title(stepDto.getTitle().trim())
                    .description(stepDto.getDescription().trim())
                    .imageUrls(stepDto.getImageUrls() != null
                            ? new ArrayList<>(stepDto.getImageUrls())
                            : new ArrayList<>())
                    .preparationType(stepDto.getPreparationType())
                    .durationMinutes(stepDto.getDurationMinutes())
                    .build();
            recipe.getSteps().add(step);
        }

        if (request.getTotalDurationMinutes() != null) {
            recipe.setTotalDurationMinutes(request.getTotalDurationMinutes());
        } else {
            recipe.setTotalDurationMinutes(computedMinutes > 0 ? computedMinutes : 15);
        }
    }

    public RecipeResponseDTO toResponseDTO(Recipe recipe) {
        List<RecipeIngredientDTO> ingredientDTOs = recipe.getIngredients().stream()
                .map(ri -> {
                    Ingredient ing = ri.getIngredient();
                    Set<String> allergenNames = ing.getAllergens() == null
                            ? Collections.emptySet()
                            : ing.getAllergens().stream().map(Allergen::getName).collect(Collectors.toSet());

                    return RecipeIngredientDTO.builder()
                            .id(ri.getId())
                            .ingredientId(ing.getId())
                            .ingredientName(ing.getName())
                            .categoryName(ing.getCategory() != null ? ing.getCategory().getName() : null)
                            .ingredientType(ing.getType())
                            .brandName(ing.getBrandName())
                            .allergens(allergenNames)
                            .quantity(ri.getQuantity())
                            .unit(ri.getUnit())
                            .build();
                })
                .toList();

        List<PreparationStepDTO> stepDTOs = recipe.getSteps().stream()
                .sorted(Comparator.comparingInt(PreparationStep::getStepOrder))
                .map(step -> PreparationStepDTO.builder()
                        .id(step.getId())
                        .stepOrder(step.getStepOrder())
                        .title(step.getTitle())
                        .description(step.getDescription())
                        .imageUrls(step.getImageUrls() != null ? new ArrayList<>(step.getImageUrls()) : List.of())
                        .preparationType(step.getPreparationType())
                        .durationMinutes(step.getDurationMinutes())
                        .build())
                .toList();

        return RecipeResponseDTO.builder()
                .id(recipe.getId())
                .title(recipe.getTitle())
                .story(recipe.getStory())
                .mealType(recipe.getMealType())
                .dishType(recipe.getDishType())
                .dietType(recipe.getDietType())
                .defaultPortions(recipe.getDefaultPortions())
                .totalDurationMinutes(recipe.getTotalDurationMinutes())
                .mainImageUrl(recipe.getMainImageUrl())
                .additionalImages(recipe.getAdditionalImages() != null
                        ? new ArrayList<>(recipe.getAdditionalImages())
                        : List.of())
                .videoUrl(recipe.getVideoUrl())
                .country(recipe.getCountry())
                .region(recipe.getRegion())
                .city(recipe.getCity())
                .originLatitude(recipe.getOriginLatitude())
                .originLongitude(recipe.getOriginLongitude())
                .authorId(recipe.getAuthor() != null ? recipe.getAuthor().getId() : null)
                .authorUsername(recipe.getAuthor() != null ? recipe.getAuthor().getUsername() : null)
                .authorRegion(recipe.getAuthorRegion())
                .averageRating(recipe.getAverageRating())
                .ratingsCount(recipe.getRatingsCount())
                .createdAt(recipe.getCreatedAt())
                .allergens(recipe.getAllergens())
                .ingredients(ingredientDTOs)
                .steps(stepDTOs)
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