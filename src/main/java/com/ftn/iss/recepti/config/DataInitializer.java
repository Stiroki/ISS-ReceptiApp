package com.ftn.iss.recepti.config;

import com.ftn.iss.recepti.model.*;
import com.ftn.iss.recepti.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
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
        // 1. Korisnici (ROLE_ADMIN i ROLE_USER)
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

        // 2. Šifarnici (bez duplikata na create i update)
        Set<String> existingRecipeTypes = recipeTypeRepo.findAll().stream()
                .map(RecipeType::getName)
                .filter(name -> name != null)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        ensureRecipeType(existingRecipeTypes, "Doručak");
        ensureRecipeType(existingRecipeTypes, "Ručak");
        ensureRecipeType(existingRecipeTypes, "Večera");
        ensureRecipeType(existingRecipeTypes, "Desert");

        MealType dorucak = getOrCreateMealType("Doručak");
        MealType rucak = getOrCreateMealType("Ručak");
        getOrCreateMealType("Večera");
        MealType uzina = getOrCreateMealType("Užina");

        DishType glavnoJelo = getOrCreateDishType("Glavno jelo");
        DishType desert = getOrCreateDishType("Desert");
        DishType predjelo = getOrCreateDishType("Predjelo");
        getOrCreateDishType("Čorba");

        DietType standardna = getOrCreateDietType("Standardna");
        DietType vegetarijanska = getOrCreateDietType("Vegetarijanska");
        getOrCreateDietType("Veganska");
        getOrCreateDietType("Bez glutena");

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

        // 3. Namirnice (10 kom: 3 BRANDED + 7 GENERIC)
        Set<String> existingNames = ingredientRepo.findAll().stream()
                .map(Ingredient::getName)
                .filter(name -> name != null)
                .map(String::toLowerCase)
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

        // 4. Recepti (3 kompletna recepta sa različitim PreparationType vrednostima)
        String piletinaTitle = "Sočni pileći file sa paradajzom i sirom";
        Recipe piletina = findRecipeByTitle(piletinaTitle);
        if (piletina == null) {
            piletina = new Recipe();
            piletina.setTitle(piletinaTitle);
            piletina.setStory("Brz i lagan ručak iz tiganja sa aromatičnim paradajzom i topljenim sirom.");
            piletina.setDefaultPortions(2);
            piletina.setTotalDurationMinutes(30);
            piletina.setMainImageUrl("https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=800");
            piletina.setAdditionalImages(new ArrayList<>(List.of(
                    "https://images.unsplash.com/photo-1598515214211-89d3c73ae83b?w=800"
            )));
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
            piletina = recipeRepo.save(piletina);
        }

        String kolacTitle = "Brzi kremasti kolač sa mlevenom Plazmom i orasima";
        Recipe kolac = findRecipeByTitle(kolacTitle);
        if (kolac == null) {
            kolac = new Recipe();
            kolac.setTitle(kolacTitle);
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
            kolac = recipeRepo.save(kolac);
        }

        String omletTitle = "Domaći proteinski omlet sa sirom i paradajzom";
        Recipe omlet = findRecipeByTitle(omletTitle);
        if (omlet == null) {
            omlet = new Recipe();
            omlet.setTitle(omletTitle);
            omlet.setStory("Jednostavan doručak gotov za manje od 15 minuta.");
            omlet.setDefaultPortions(1);
            omlet.setTotalDurationMinutes(12);
            omlet.setMainImageUrl("https://images.unsplash.com/photo-1510693206972-df098062cb71?w=800");
            omlet.setCountry("Srbija");
            omlet.setRegion("Vojvodina");
            omlet.setCity("Novi Sad");
            omlet.setOriginLatitude(45.2671);
            omlet.setOriginLongitude(19.8335);
            omlet.setAverageRating(4.6);
            omlet.setRatingsCount(7);
            omlet.setCreatedAt(LocalDateTime.now().minusDays(3));
            omlet.setAuthor(marko);
            omlet.setMealType(dorucak);
            omlet.setDishType(predjelo);
            omlet.setDietType(vegetarijanska);

            omlet.addIngredient(new RecipeIngredient(omlet, jaja, 3.0, "komad", false));
            omlet.addIngredient(new RecipeIngredient(omlet, gaudaSir, 50.0, "gram", false));
            omlet.addIngredient(new RecipeIngredient(omlet, paradajz, 1.0, "komad", false));
            omlet.addIngredient(new RecipeIngredient(omlet, maslinovoUlje, 1.0, "kašika", false));
            omlet.addIngredient(new RecipeIngredient(omlet, so, null, "po ukusu", false));

            omlet.addStep(createStep(1, "Priprema smese", "Umutite jaja sa solju i sitno naseckajte paradajz.", PreparationType.BEZ_TERMICKE_OBRADE, null));
            omlet.addStep(createStep(2, "Prženje omleta", "Zagrejte maslinovo ulje i ispecite omlet na srednjoj vatri uz dodavanje sira.", PreparationType.PRZENJE, 6));
            omlet.addStep(createStep(3, "Serviranje", "Ostavite kratko da se sir poveže, preklopite i poslužite uz paradajz.", PreparationType.OSTALO, 2));
            omlet = recipeRepo.save(omlet);
        }

        // 5. Prijave (NOVA, PRIHVACENA, ODBIJENA sa rejectionReason)
        Set<ReportStatus> existingStatuses = reportRepo.findAll().stream()
                .map(Report::getStatus)
                .filter(status -> status != null)
                .collect(Collectors.toSet());

        List<Report> reportsToSave = new ArrayList<>();

        if (!existingStatuses.contains(ReportStatus.NOVA)) {
            Report rNova = new Report();
            rNova.setReporter(marko);
            rNova.setTargetType(ReportTargetType.RECIPE);
            rNova.setTargetId(kolac.getId());
            rNova.setTargetTitleOrPreview("Recept: " + kolac.getTitle());
            rNova.setReason("Navedena količina mleka ne odgovara prikazanoj gustini fila na fotografiji.");
            rNova.setStatus(ReportStatus.NOVA);
            rNova.setCreatedAt(LocalDateTime.now().minusHours(5));
            reportsToSave.add(rNova);
        }

        if (!existingStatuses.contains(ReportStatus.PRIHVACENA)) {
            Report rPrihvacena = new Report();
            rPrihvacena.setReporter(milana);
            rPrihvacena.setTargetType(ReportTargetType.IMAGE);
            rPrihvacena.setTargetId(piletina.getId());
            rPrihvacena.setTargetTitleOrPreview("Slika recepta: " + piletina.getTitle());
            rPrihvacena.setReason("Dodatna fotografija je sadržala neadekvatan tekst i uklonjena je nakon pregleda.");
            rPrihvacena.setStatus(ReportStatus.PRIHVACENA);
            rPrihvacena.setCreatedAt(LocalDateTime.now().minusDays(1));
            reportsToSave.add(rPrihvacena);
        }

        if (!existingStatuses.contains(ReportStatus.ODBIJENA)) {
            Report rOdbijena = new Report();
            rOdbijena.setReporter(marko);
            rOdbijena.setTargetType(ReportTargetType.IMAGE);
            rOdbijena.setTargetId(omlet.getId());
            rOdbijena.setTargetTitleOrPreview("Slika recepta: " + omlet.getTitle());
            rOdbijena.setReason("Dodatna fotografija nije dovoljno oštra i sadrži vodeni žig.");
            rOdbijena.setStatus(ReportStatus.ODBIJENA);
            rOdbijena.setRejectionReason("Fotografija je dovoljno oštra i ne sadrži vodeni žig; prijava nije osnovana.");
            rOdbijena.setCreatedAt(LocalDateTime.now().minusDays(2));
            reportsToSave.add(rOdbijena);
        }

        if (!reportsToSave.isEmpty()) {
            reportRepo.saveAll(reportsToSave);
        }
    }

    private void ensureRecipeType(Set<String> existingNames, String name) {
        if (existingNames.contains(name.toLowerCase())) {
            return;
        }
        recipeTypeRepo.save(new RecipeType(name));
        existingNames.add(name.toLowerCase());
    }

    private MealType getOrCreateMealType(String name) {
        return mealTypeRepo.findByNameIgnoreCase(name)
                .orElseGet(() -> mealTypeRepo.save(new MealType(name)));
    }

    private DishType getOrCreateDishType(String name) {
        return dishTypeRepo.findByNameIgnoreCase(name)
                .orElseGet(() -> dishTypeRepo.save(new DishType(name)));
    }

    private DietType getOrCreateDietType(String name) {
        return dietTypeRepo.findByNameIgnoreCase(name)
                .orElseGet(() -> dietTypeRepo.save(new DietType(name)));
    }

    private IngredientCategory getOrCreateCategory(String name) {
        return categoryRepo.findAll().stream()
                .filter(c -> c.getName() != null && c.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> categoryRepo.save(new IngredientCategory(name)));
    }

    private Allergen getOrCreateAllergen(String name) {
        return allergenRepo.findAll().stream()
                .filter(a -> a.getName() != null && a.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> allergenRepo.save(new Allergen(name)));
    }

    private Ingredient ensureIngredient(Set<String> existingNames, String name, IngredientType type,
                                        String brand, String unit, IngredientCategory category, Set<Allergen> allergens) {
        if (existingNames.contains(name.toLowerCase())) {
            return ingredientRepo.findAll().stream()
                    .filter(i -> i.getName() != null && i.getName().equalsIgnoreCase(name))
                    .findFirst()
                    .orElseThrow();
        }
        Ingredient ing = new Ingredient();
        ing.setName(name);
        ing.setType(type);
        ing.setBrand(brand);
        ing.setDefaultUnit(unit);
        ing.setCategory(category);
        ing.setAllergens(new HashSet<>(allergens));
        Ingredient saved = ingredientRepo.save(ing);
        existingNames.add(name.toLowerCase());
        return saved;
    }

    private Recipe findRecipeByTitle(String title) {
        return recipeRepo.findAll().stream()
                .filter(r -> r.getTitle() != null && r.getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElse(null);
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