package com.ftn.iss.recepti.config;

import com.ftn.iss.recepti.model.*;
import com.ftn.iss.recepti.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepo;
    private final RecipeTypeRepository recipeTypeRepo;
    private final MealTypeRepository mealTypeRepo;
    private final DishTypeRepository dishTypeRepo;
    private final DietTypeRepository dietTypeRepo;
    private final IngredientCategoryRepository categoryRepo;
    private final AllergenRepository allergenRepo;
    private final IngredientRepository ingredientRepo;
    private final RecipeRepository recipeRepo;
    private final ReportRepository reportRepo;
    private final PasswordEncoder encoder;

    public DataInitializer(UserRepository userRepo,
                           RecipeTypeRepository recipeTypeRepo,
                           MealTypeRepository mealTypeRepo,
                           DishTypeRepository dishTypeRepo,
                           DietTypeRepository dietTypeRepo,
                           IngredientCategoryRepository categoryRepo,
                           AllergenRepository allergenRepo,
                           IngredientRepository ingredientRepo,
                           RecipeRepository recipeRepo,
                           ReportRepository reportRepo,
                           PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.recipeTypeRepo = recipeTypeRepo;
        this.mealTypeRepo = mealTypeRepo;
        this.dishTypeRepo = dishTypeRepo;
        this.dietTypeRepo = dietTypeRepo;
        this.categoryRepo = categoryRepo;
        this.allergenRepo = allergenRepo;
        this.ingredientRepo = ingredientRepo;
        this.recipeRepo = recipeRepo;
        this.reportRepo = reportRepo;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Korisnici
        User milana = userRepo.findByUsername("milana_chef").orElseGet(() -> {
            User u = new User();
            u.setUsername("milana_chef");
            u.setEmail("milana@ftn.uns.ac.rs");
            u.setPassword(encoder.encode("admin123"));
            u.setRole(Role.ADMIN);
            u.setRegion("Vojvodina, Srbija");
            u.setBio("Ljubitelj domaće kuhinje i brzih recepata.");
            u.setProfileImageUrl("https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=300");
            return userRepo.save(u);
        });

        User marko = userRepo.findByUsername("marko_kuvar").orElseGet(() -> {
            User u = new User();
            u.setUsername("marko_kuvar");
            u.setEmail("marko@ftn.uns.ac.rs");
            u.setPassword(encoder.encode("user123"));
            u.setRole(Role.USER);
            u.setRegion("Šumadija, Srbija");
            u.setBio("Tradicionalna jela i specijaliteti sa roštilja.");
            u.setProfileImageUrl("https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=300");
            return userRepo.save(u);
        });

        // 2. Šifarnici
        if (recipeTypeRepo.count() == 0) {
            recipeTypeRepo.saveAll(List.of(
                    new RecipeType("Doručak"),
                    new RecipeType("Ručak"),
                    new RecipeType("Večera"),
                    new RecipeType("Desert")
            ));
        }

        if (mealTypeRepo.count() == 0) {
            mealTypeRepo.saveAll(List.of(
                    new MealType("Doručak"),
                    new MealType("Ručak"),
                    new MealType("Večera"),
                    new MealType("Užina")
            ));
        }

        if (dishTypeRepo.count() == 0) {
            dishTypeRepo.saveAll(List.of(
                    new DishType("Glavno jelo"),
                    new DishType("Desert"),
                    new DishType("Predjelo"),
                    new DishType("Čorba")
            ));
        }

        if (dietTypeRepo.count() == 0) {
            dietTypeRepo.saveAll(List.of(
                    new DietType("Standardna"),
                    new DietType("Vegetarijanska"),
                    new DietType("Veganska"),
                    new DietType("Bez glutena")
            ));
        }

        IngredientCategory mlecni = getOrCreateCategory("Mlečni proizvodi");
        IngredientCategory zitarice = getOrCreateCategory("Žitarice i brašna");
        IngredientCategory meso = getOrCreateCategory("Meso i jaja");
        IngredientCategory povrce = getOrCreateCategory("Povrće i voće");
        IngredientCategory zacini = getOrCreateCategory("Ulja i začini");
        IngredientCategory orasasti = getOrCreateCategory("Orašasti plodovi");

        Allergen laktoza = getOrCreateAllergen("Laktoza");
        Allergen gluten = getOrCreateAllergen("Gluten");
        Allergen jajaAlergen = getOrCreateAllergen("Jaja");
        Allergen orasastiAlergen = getOrCreateAllergen("Orašasti plodovi");

        // 3. Namirnice (dodaje one koje nedostaju)
        Set<String> existingNames = ingredientRepo.findAll().stream()
                .map(i -> i.getName().toLowerCase())
                .collect(Collectors.toSet());

        Ingredient mleko = ensureIngredient(existingNames, "Moja Kravica mleko", IngredientType.BRANDED, "Imlek", "mililitar", mlecni, Set.of(laktoza));
        Ingredient plazma = ensureIngredient(existingNames, "Plazma mlevena", IngredientType.BRANDED, "Bambi", "gram", zitarice, Set.of(gluten, laktoza));
        Ingredient brasno = ensureIngredient(existingNames, "Pšenično brašno T-400", IngredientType.GENERIC, null, "gram", zitarice, Set.of(gluten));
        Ingredient jaja = ensureIngredient(existingNames, "Jaja", IngredientType.GENERIC, null, "komad", meso, Set.of(jajaAlergen));
        Ingredient maslinovoUlje = ensureIngredient(existingNames, "Maslinovo ulje", IngredientType.GENERIC, null, "kašika", zacini, Set.of());
        Ingredient pileciFile = ensureIngredient(existingNames, "Pileći file", IngredientType.GENERIC, null, "gram", meso, Set.of());
        Ingredient paradajz = ensureIngredient(existingNames, "Paradajz", IngredientType.GENERIC, null, "komad", povrce, Set.of());
        Ingredient so = ensureIngredient(existingNames, "So", IngredientType.GENERIC, null, "po ukusu", zacini, Set.of());
        Ingredient gaudaSir = ensureIngredient(existingNames, "President Gauda sir", IngredientType.BRANDED, "President", "gram", mlecni, Set.of(laktoza));
        Ingredient orah = ensureIngredient(existingNames, "Orah jezgro", IngredientType.GENERIC, null, "gram", orasasti, Set.of(orasastiAlergen));

        // 4. Recepti
        if (recipeRepo.count() == 0) {
            MealType rucak = mealTypeRepo.findByNameIgnoreCase("Ručak").orElseThrow();
            MealType uzina = mealTypeRepo.findByNameIgnoreCase("Užina").orElseThrow();
            DishType glavnoJelo = dishTypeRepo.findByNameIgnoreCase("Glavno jelo").orElseThrow();
            DishType desert = dishTypeRepo.findByNameIgnoreCase("Desert").orElseThrow();
            DietType standardna = dietTypeRepo.findByNameIgnoreCase("Standardna").orElseThrow();

            Recipe piletina = new Recipe();
            piletina.setTitle("Sočni pileći file sa paradajzom i sirom");
            piletina.setStory("Brz i lagan ručak iz tiganja sa aromatičnim paradajzom i topljenim sirom.");
            piletina.setDefaultPortions(2);
            piletina.setTotalDurationMinutes(30);
            piletina.setMainImageUrl("https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=800");
            piletina.setAdditionalImages(List.of("https://images.unsplash.com/photo-1598515214211-89d3c73ae83b?w=800"));
            piletina.setCountry("Srbija");
            piletina.setRegion("Vojvodina");
            piletina.setCity("Novi Sad");
            piletina.setOriginLatitude(45.2671);
            piletina.setOriginLongitude(19.8335);
            piletina.setAverageRating(4.8);
            piletina.setRatingsCount(12);
            piletina.setCreatedAt(LocalDateTime.now().minusDays(2));
            piletina.setAuthor(marko);
            piletina.setMealType(rucak);
            piletina.setDishType(glavnoJelo);
            piletina.setDietType(standardna);

            piletina.addIngredient(new RecipeIngredient(piletina, pileciFile, 400.0, "gram", false));
            piletina.addIngredient(new RecipeIngredient(piletina, paradajz, 2.0, "komad", false));
            piletina.addIngredient(new RecipeIngredient(piletina, gaudaSir, 100.0, "gram", false));
            piletina.addIngredient(new RecipeIngredient(piletina, maslinovoUlje, 2.0, "kašika", false));
            piletina.addIngredient(new RecipeIngredient(piletina, so, null, "po ukusu", false));

            piletina.addStep(createStep(1, "Priprema mesa", "Isecite pileći file na šnicle i začinite solju po ukusu.", PreparationType.BEZ_TERMICKE_OBRADE, null));
            piletina.addStep(createStep(2, "Prženje piletine", "Zagrejte maslinovo ulje u tiganju i propržite šnicle sa obe strane dok ne porumene.", PreparationType.PRZENJE, 15));
            piletina.addStep(createStep(3, "Zapečenje sa paradajzom i sirom", "Preko mesa poređajte kolutove paradajza i rendani gauda sir, pa kratko zapecite.", PreparationType.PECENJE, 10));
            recipeRepo.save(piletina);

            Recipe kolac = new Recipe();
            kolac.setTitle("Brzi kremasti kolač sa mlevenom Plazmom i orasima");
            kolac.setStory("Domaći desert koji se priprema za manje od 25 minuta.");
            kolac.setDefaultPortions(6);
            kolac.setTotalDurationMinutes(25);
            kolac.setMainImageUrl("https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=800");
            kolac.setCountry("Srbija");
            kolac.setRegion("Šumadija");
            kolac.setCity("Beograd");
            kolac.setOriginLatitude(44.7866);
            kolac.setOriginLongitude(20.4489);
            kolac.setAverageRating(4.9);
            kolac.setRatingsCount(19);
            kolac.setCreatedAt(LocalDateTime.now().minusDays(1));
            kolac.setAuthor(milana);
            kolac.setMealType(uzina);
            kolac.setDishType(desert);
            kolac.setDietType(standardna);

            kolac.addIngredient(new RecipeIngredient(kolac, plazma, 300.0, "gram", false));
            kolac.addIngredient(new RecipeIngredient(kolac, mleko, 250.0, "mililitar", false));
            kolac.addIngredient(new RecipeIngredient(kolac, orah, 100.0, "gram", true));
            kolac.addIngredient(new RecipeIngredient(kolac, jaja, 2.0, "komad", false));
            kolac.addIngredient(new RecipeIngredient(kolac, brasno, 50.0, "gram", false));

            kolac.addStep(createStep(1, "Kuvanje krema", "Umutite jaja sa brašnom i zakuvajte u toplom Moja Kravica mleku uz stalno mešanje.", PreparationType.KUVANJE, 10));
            kolac.addStep(createStep(2, "Spajanje sa Plazmom", "U topao krem umešajte mlevenu Plazmu i seckane orahe, pa oblikujte u kalupu.", PreparationType.BEZ_TERMICKE_OBRADE, null));
            recipeRepo.save(kolac);
        }

        // 5. Prijave
        if (reportRepo.count() == 0) {
            List<Recipe> allRecipes = recipeRepo.findAll();
            if (!allRecipes.isEmpty()) {
                Recipe first = allRecipes.get(0);
                Recipe second = allRecipes.size() > 1 ? allRecipes.get(1) : first;

                Report r1 = new Report();
                r1.setReporter(marko);
                r1.setTargetType(ReportTargetType.RECIPE);
                r1.setTargetId(second.getId());
                r1.setTargetTitleOrPreview("Recept: " + second.getTitle());
                r1.setReason("Navedena količina mleka ne odgovara prikazanoj gustini fila na fotografiji.");
                r1.setStatus(ReportStatus.NOVA);
                r1.setCreatedAt(LocalDateTime.now().minusHours(5));

                Report r2 = new Report();
                r2.setReporter(milana);
                r2.setTargetType(ReportTargetType.IMAGE);
                r2.setTargetId(first.getId());
                r2.setTargetTitleOrPreview("Slika recepta: " + first.getTitle());
                r2.setReason("Dodatna fotografija nije dovoljno oštra i sadrži vodeni žig.");
                r2.setStatus(ReportStatus.NOVA);
                r2.setCreatedAt(LocalDateTime.now().minusHours(2));

                reportRepo.saveAll(List.of(r1, r2));
            }
        }
    }

    private IngredientCategory getOrCreateCategory(String name) {
        return categoryRepo.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> categoryRepo.save(new IngredientCategory(name)));
    }

    private Allergen getOrCreateAllergen(String name) {
        return allergenRepo.findAll().stream()
                .filter(a -> a.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> allergenRepo.save(new Allergen(name)));
    }

    private Ingredient ensureIngredient(Set<String> existingNames, String name, IngredientType type,
                                        String brand, String unit, IngredientCategory category, Set<Allergen> allergens) {
        if (existingNames.contains(name.toLowerCase())) {
            return ingredientRepo.findAll().stream()
                    .filter(i -> i.getName().equalsIgnoreCase(name))
                    .findFirst()
                    .orElseThrow();
        }
        Ingredient ing = new Ingredient();
        ing.setName(name);
        ing.setType(type);
        ing.setBrand(brand);
        ing.setDefaultUnit(unit);
        ing.setCategory(category);
        ing.setAllergens(allergens);
        Ingredient saved = ingredientRepo.save(ing);
        existingNames.add(name.toLowerCase());
        return saved;
    }

    private PreparationStep createStep(int order, String title, String desc,
                                       PreparationType type, Integer durationMinutes) {
        PreparationStep step = new PreparationStep();
        step.setStepOrder(order);
        step.setTitle(title);
        step.setDescription(desc);
        step.setPreparationType(type);
        step.setDurationMinutes(durationMinutes);
        return step;
    }
}