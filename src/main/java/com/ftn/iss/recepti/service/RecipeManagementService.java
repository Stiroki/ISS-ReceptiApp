package com.ftn.iss.recepti.service;

import com.ftn.iss.recepti.dto.RecipeDTOs.*;
import com.ftn.iss.recepti.exception.BadRequestException;
import com.ftn.iss.recepti.exception.ResourceNotFoundException;
import com.ftn.iss.recepti.model.*;
import com.ftn.iss.recepti.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class RecipeManagementService {

    private final RecipeRepository recipeRepo;
    private final UserRepository userRepo;
    private final IngredientRepository ingredientRepo;
    private final IngredientCategoryRepository categoryRepo;
    private final RecipeTypeRepository recipeTypeRepo;
    private final AllergenRepository allergenRepo;
    private final MealTypeRepository mealTypeRepo;
    private final DishTypeRepository dishTypeRepo;
    private final DietTypeRepository dietTypeRepo;

    public RecipeManagementService(RecipeRepository recipeRepo,
                                   UserRepository userRepo,
                                   IngredientRepository ingredientRepo,
                                   IngredientCategoryRepository categoryRepo,
                                   RecipeTypeRepository recipeTypeRepo,
                                   AllergenRepository allergenRepo,
                                   MealTypeRepository mealTypeRepo,
                                   DishTypeRepository dishTypeRepo,
                                   DietTypeRepository dietTypeRepo) {
        this.recipeRepo = recipeRepo;
        this.userRepo = userRepo;
        this.ingredientRepo = ingredientRepo;
        this.categoryRepo = categoryRepo;
        this.recipeTypeRepo = recipeTypeRepo;
        this.allergenRepo = allergenRepo;
        this.mealTypeRepo = mealTypeRepo;
        this.dishTypeRepo = dishTypeRepo;
        this.dietTypeRepo = dietTypeRepo;
    }

    @Transactional(readOnly = true)
    public List<IngredientDTO> getAllIngredients() {
        return ingredientRepo.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(this::toIngredientDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AllergenDTO> getAllAllergens() {
        return allergenRepo.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(a -> new AllergenDTO(a.getId(), a.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<IngredientCategory> getAllCategories() {
        return categoryRepo.findAll(Sort.by(Sort.Direction.ASC, "name"));
    }

    @Transactional(readOnly = true)
    public List<CatalogItemDTO> getAllRecipeTypes() {
        List<CatalogItemDTO> items = new ArrayList<>();
        mealTypeRepo.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .forEach(m -> items.add(new CatalogItemDTO(m.getId(), m.getName(), "MEAL_TYPE")));
        dishTypeRepo.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .forEach(d -> items.add(new CatalogItemDTO(d.getId(), d.getName(), "DISH_TYPE")));
        dietTypeRepo.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .forEach(dt -> items.add(new CatalogItemDTO(dt.getId(), dt.getName(), "DIET_TYPE")));
        return items;
    }

    @Transactional(readOnly = true)
    public List<MealType> getAllMealTypes() {
        return mealTypeRepo.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Transactional(readOnly = true)
    public List<DishType> getAllDishTypes() {
        return dishTypeRepo.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Transactional(readOnly = true)
    public List<DietType> getAllDietTypes() {
        return dietTypeRepo.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Transactional(readOnly = true)
    public List<RecipeResponse> getRecipesByUserId(Long userId) {
        if (!userRepo.existsById(userId)) {
            throw new ResourceNotFoundException("Korisnik sa ID " + userId + " nije pronađen.");
        }
        return recipeRepo.findByAuthorIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toRecipeResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RecipeResponse getRecipeById(Long id) {
        Recipe recipe = recipeRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recept sa ID " + id + " nije pronađen."));
        return toRecipeResponse(recipe);
    }

    public RecipeResponse createRecipe(RecipeRequest req) {
        validatePreparationSteps(req.steps());
        User author = resolveCurrentOrGivenUser(req.authorId());

        MealType mealType = mealTypeRepo.findByNameIgnoreCase(req.mealType())
                .orElseThrow(() -> new ResourceNotFoundException("Tip obroka nije pronađen: " + req.mealType()));
        DishType dishType = dishTypeRepo.findByNameIgnoreCase(req.dishType())
                .orElseThrow(() -> new ResourceNotFoundException("Tip jela nije pronađen: " + req.dishType()));
        DietType dietType = dietTypeRepo.findByNameIgnoreCase(req.dietType())
                .orElseThrow(() -> new ResourceNotFoundException("Tip ishrane nije pronađen: " + req.dietType()));

        Recipe recipe = new Recipe();
        recipe.setTitle(req.title().trim());
        recipe.setStory(req.story());
        recipe.setDefaultPortions(req.defaultPortions());
        recipe.setTotalDurationMinutes(req.totalDurationMinutes());
        recipe.setMainImageUrl(req.mainImageUrl());
        recipe.setAdditionalImages(req.additionalImages() != null ? new ArrayList<>(req.additionalImages()) : new ArrayList<>());
        recipe.setVideoUrl(req.videoUrl());
        recipe.setCountry(req.country());
        recipe.setRegion(req.region());
        recipe.setCity(req.city());
        recipe.setOriginLatitude(req.originLatitude());
        recipe.setOriginLongitude(req.originLongitude());
        recipe.setAverageRating(0.0);
        recipe.setRatingsCount(0);
        recipe.setCreatedAt(LocalDateTime.now());
        recipe.setAuthor(author);
        recipe.setAuthorRegion(author.getRegion() != null ? author.getRegion() : "Srbija");
        recipe.setMealType(mealType);
        recipe.setDishType(dishType);
        recipe.setDietType(dietType);

        populateIngredientsAndSteps(recipe, req);
        return toRecipeResponse(recipeRepo.save(recipe));
    }

    public RecipeResponse updateRecipe(Long id, RecipeRequest req) {
        Recipe recipe = recipeRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recept sa ID " + id + " nije pronađen."));

        verifyRecipeOwnership(recipe, req.authorId());
        validatePreparationSteps(req.steps());

        MealType mealType = mealTypeRepo.findByNameIgnoreCase(req.mealType())
                .orElseThrow(() -> new ResourceNotFoundException("Tip obroka nije pronađen: " + req.mealType()));
        DishType dishType = dishTypeRepo.findByNameIgnoreCase(req.dishType())
                .orElseThrow(() -> new ResourceNotFoundException("Tip jela nije pronađen: " + req.dishType()));
        DietType dietType = dietTypeRepo.findByNameIgnoreCase(req.dietType())
                .orElseThrow(() -> new ResourceNotFoundException("Tip ishrane nije pronađen: " + req.dietType()));

        recipe.setTitle(req.title().trim());
        recipe.setStory(req.story());
        recipe.setDefaultPortions(req.defaultPortions());
        recipe.setTotalDurationMinutes(req.totalDurationMinutes());
        recipe.setMainImageUrl(req.mainImageUrl());
        recipe.setAdditionalImages(req.additionalImages() != null ? new ArrayList<>(req.additionalImages()) : new ArrayList<>());
        recipe.setVideoUrl(req.videoUrl());
        recipe.setCountry(req.country());
        recipe.setRegion(req.region());
        recipe.setCity(req.city());
        recipe.setOriginLatitude(req.originLatitude());
        recipe.setOriginLongitude(req.originLongitude());
        recipe.setMealType(mealType);
        recipe.setDishType(dishType);
        recipe.setDietType(dietType);

        recipe.getIngredients().clear();
        recipe.getSteps().clear();
        populateIngredientsAndSteps(recipe, req);

        return toRecipeResponse(recipeRepo.save(recipe));
    }

    public void deleteRecipe(Long id, Long authorId) {
        Recipe recipe = recipeRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recept sa ID " + id + " nije pronađen."));

        verifyRecipeOwnership(recipe, authorId);
        recipeRepo.delete(recipe);
    }

    private void verifyRecipeOwnership(Recipe recipe, Long explicitAuthorId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            if (!Objects.equals(recipe.getAuthor().getUsername(), auth.getName())) {
                throw new AccessDeniedException("Nemate dozvolu da menjate ili brišete tuđi recept.");
            }
            return;
        }
        if (explicitAuthorId != null && !Objects.equals(recipe.getAuthor().getId(), explicitAuthorId)) {
            throw new AccessDeniedException("Nemate dozvolu da menjate ili brišete tuđi recept.");
        }
    }

    private User resolveCurrentOrGivenUser(Long explicitUserId) {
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

    private void validatePreparationSteps(List<PreparationStepDTO> steps) {
        if (steps == null || steps.isEmpty()) {
            throw new BadRequestException("Recept mora sadržati barem jedan korak pripreme.");
        }
        for (int i = 0; i < steps.size(); i++) {
            PreparationStepDTO step = steps.get(i);
            PreparationType type = step.preparationType();
            boolean durationOptional =
                    type == PreparationType.BEZ_TERMICKE_OBRADE || type == PreparationType.OSTALO;

            if (!durationOptional && (step.durationMinutes() == null || step.durationMinutes() <= 0)) {
                throw new BadRequestException(
                        "Korak " + (i + 1) + " (" + step.title() + ") zahteva vreme trajanja veće od 0 minuta."
                );
            }
            if (durationOptional && step.durationMinutes() != null && step.durationMinutes() < 0) {
                throw new BadRequestException(
                        "Korak " + (i + 1) + " (" + step.title() + ") ne može imati negativno vreme trajanja."
                );
            }
        }
    }

    private void populateIngredientsAndSteps(Recipe recipe, RecipeRequest req) {
        for (RecipeIngredientRequest item : req.ingredients()) {
            Ingredient ingredient = ingredientRepo.findById(item.ingredientId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Namirnica sa ID " + item.ingredientId() + " nije pronađena."));

            RecipeIngredient ri = new RecipeIngredient();
            ri.setIngredient(ingredient);
            ri.setQuantity(item.quantity());
            ri.setUnit(item.unit() != null && !item.unit().isBlank() ? item.unit() : ingredient.getDefaultUnit());
            ri.setOptional(item.isOptional());
            recipe.addIngredient(ri);
        }

        for (int i = 0; i < req.steps().size(); i++) {
            PreparationStepDTO sDto = req.steps().get(i);
            PreparationStep step = new PreparationStep();
            step.setStepOrder(sDto.stepOrder() != null ? sDto.stepOrder() : i + 1);
            step.setTitle(sDto.title().trim());
            step.setDescription(sDto.description().trim());
            step.setPreparationType(sDto.preparationType());
            step.setDurationMinutes(sDto.durationMinutes());
            step.setImageUrls(sDto.imageUrls() != null ? new ArrayList<>(sDto.imageUrls()) : new ArrayList<>());
            recipe.addStep(step);
        }
    }

    public IngredientDTO toIngredientDTO(Ingredient ing) {
        List<AllergenDTO> allergens = ing.getAllergens().stream()
                .map(a -> new AllergenDTO(a.getId(), a.getName()))
                .toList();
        return new IngredientDTO(
                ing.getId(),
                ing.getName(),
                ing.getType(),
                ing.isBranded(),
                ing.getBrand(),
                ing.getBrand(),
                ing.getDefaultUnit(),
                ing.getCategory(),
                allergens
        );
    }

    public RecipeResponse toRecipeResponse(Recipe r) {
        Set<AllergenDTO> uniqueAllergens = new LinkedHashSet<>();
        List<RecipeIngredientResponse> ingredientResponses = new ArrayList<>();

        for (RecipeIngredient ri : r.getIngredients()) {
            IngredientDTO ingDto = toIngredientDTO(ri.getIngredient());
            uniqueAllergens.addAll(ingDto.allergens());

            ingredientResponses.add(new RecipeIngredientResponse(
                    ri.getId(),
                    ri.getIngredient().getId(),
                    ingDto,
                    ri.getQuantity(),
                    ri.getQuantity(),
                    ri.getUnit(),
                    ri.isOptional()
            ));
        }

        List<PreparationStepDTO> stepResponses = r.getSteps().stream()
                .sorted(Comparator.comparingInt(PreparationStep::getStepOrder))
                .map(s -> new PreparationStepDTO(
                        s.getId(),
                        s.getStepOrder(),
                        s.getTitle(),
                        s.getDescription(),
                        new ArrayList<>(s.getImageUrls()),
                        s.getPreparationType(),
                        s.getDurationMinutes()
                ))
                .toList();

        return new RecipeResponse(
                r.getId(),
                r.getTitle(),
                r.getStory(),
                r.getMealType() != null ? r.getMealType().getName() : null,
                r.getDishType() != null ? r.getDishType().getName() : null,
                r.getDietType() != null ? r.getDietType().getName() : null,
                r.getDefaultPortions(),
                r.getTotalDurationMinutes(),
                r.getMainImageUrl(),
                new ArrayList<>(r.getAdditionalImages()),
                r.getVideoUrl(),
                r.getCountry(),
                r.getRegion(),
                r.getCity(),
                r.getOriginLatitude(),
                r.getOriginLongitude(),
                r.getAverageRating(),
                r.getRatingsCount(),
                r.getCreatedAt(),
                r.getAuthor().getId(),
                r.getAuthor().getUsername(),
                ingredientResponses,
                ingredientResponses,
                stepResponses,
                uniqueAllergens
        );
    }
}