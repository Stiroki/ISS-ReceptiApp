package com.ftn.iss.recepti.config;

import com.ftn.iss.recepti.model.*;
import com.ftn.iss.recepti.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final IngredientCategoryRepository categoryRepository;
    private final AllergenRepository allergenRepository;
    private final RecipeTypeRepository recipeTypeRepository;
    private final IngredientRepository ingredientRepository;
    private final RecipeRepository recipeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        // 1. Korisnici
        User milana = userRepository.save(User.builder()
                .username("milana_chef")
                .email("milana@ftn.uns.ac.rs")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .region("Vojvodina, Srbija")
                .bio("Ljubitelj domaće kuhinje i brzih recepata.")
                .profileImageUrl("https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=300")
                .enabled(true)
                .build());

        User marko = userRepository.save(User.builder()
                .username("marko_kuvar")
                .email("marko@ftn.uns.ac.rs")
                .password(passwordEncoder.encode("user123"))
                .role(Role.USER)
                .region("Šumadija, Srbija")
                .bio("Tradicionalna jela i specijaliteti sa roštilja.")
                .profileImageUrl("https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=300")
                .enabled(true)
                .build());

        // 2. Kategorije namirnica
        IngredientCategory catZitarice = categoryRepository.save(new IngredientCategory(null, "žitarice"));
        IngredientCategory catMlecni = categoryRepository.save(new IngredientCategory(null, "mlečni proizvodi"));
        IngredientCategory catMeso = categoryRepository.save(new IngredientCategory(null, "meso"));
        IngredientCategory catZacini = categoryRepository.save(new IngredientCategory(null, "začini"));
        IngredientCategory catOrasasti = categoryRepository.save(new IngredientCategory(null, "orašasti plodovi"));
        categoryRepository.save(new IngredientCategory(null, "povrće"));
        categoryRepository.save(new IngredientCategory(null, "voće"));
        categoryRepository.save(new IngredientCategory(null, "riba"));

        // 3. Alergeni
        Allergen gluten = allergenRepository.save(new Allergen(null, "gluten"));
        Allergen mleko = allergenRepository.save(new Allergen(null, "mleko"));
        Allergen jaja = allergenRepository.save(new Allergen(null, "jaja"));
        Allergen kikiriki = allergenRepository.save(new Allergen(null, "kikiriki"));
        allergenRepository.save(new Allergen(null, "orašasti plodovi"));
        allergenRepository.save(new Allergen(null, "soja"));

        // 4. Tipovi recepata
        for (String typeName : List.of(
                "doručak", "ručak", "večera", "glavna jela", "predjela", "salate", "deserti", "pića",
                "supa", "testenina", "pica", "sendvič", "jelo od mesa", "pekarski proizvod", "kolač", "palačinke",
                "vegetarijanska", "veganska", "posna", "mrsna", "hrono", "pesketarijanska"
        )) {
            recipeTypeRepository.save(new RecipeType(null, typeName));
        }

        // 5. Namirnice (generičke i brendirane, povezane sa alergenima)
        Ingredient brasno = ingredientRepository.save(Ingredient.builder()
                .name("Brašno tip 400")
                .category(catZitarice)
                .defaultUnit("gram")
                .type(IngredientType.GENERIC)
                .branded(false)
                .allergens(Set.of(gluten))
                .build());

        Ingredient mlekoIng = ingredientRepository.save(Ingredient.builder()
                .name("Mleko 2.8%")
                .category(catMlecni)
                .defaultUnit("mililitar")
                .type(IngredientType.BRANDED)
                .branded(true)
                .brandName("Imlek Moja Kravica")
                .allergens(Set.of(mleko))
                .build());

        Ingredient jajaIng = ingredientRepository.save(Ingredient.builder()
                .name("Jaja")
                .category(catMeso)
                .defaultUnit("komad")
                .type(IngredientType.GENERIC)
                .branded(false)
                .allergens(Set.of(jaja))
                .build());

        Ingredient kikirikiPuter = ingredientRepository.save(Ingredient.builder()
                .name("Kikiriki puter")
                .category(catOrasasti)
                .defaultUnit("gram")
                .type(IngredientType.BRANDED)
                .branded(true)
                .brandName("GymBeam")
                .allergens(Set.of(kikiriki))
                .build());

        Ingredient so = ingredientRepository.save(Ingredient.builder()
                .name("So")
                .category(catZacini)
                .defaultUnit("po ukusu")
                .type(IngredientType.GENERIC)
                .branded(false)
                .allergens(Set.of())
                .build());

        // 6. Kompletni recepti sa sastojcima, koracima pripreme i automatskim alergenima
        Recipe hleb = Recipe.builder()
                .title("Domaći hleb iz rerne")
                .story("Porodični recept moje bake koji uspeva baš svaki put.")
                .mealType("doručak")
                .dishType("pekarski proizvod")
                .dietType("vegetarijanska")
                .defaultPortions(4)
                .totalDurationMinutes(50)
                .mainImageUrl("https://images.unsplash.com/photo-1509440159596-0249088772ff?w=600")
                .country("Srbija")
                .region("Vojvodina")
                .city("Novi Sad")
                .originLatitude(45.2671)
                .originLongitude(19.8335)
                .author(milana)
                .authorRegion(milana.getRegion())
                .averageRating(4.8)
                .ratingsCount(12)
                .createdAt(LocalDateTime.now().minusDays(5))
                .allergens(Set.of(gluten, mleko, jaja))
                .build();

        hleb.getIngredients().addAll(List.of(
                RecipeIngredient.builder().recipe(hleb).ingredient(brasno).quantity(500.0).unit("gram").build(),
                RecipeIngredient.builder().recipe(hleb).ingredient(mlekoIng).quantity(250.0).unit("mililitar").build(),
                RecipeIngredient.builder().recipe(hleb).ingredient(jajaIng).quantity(3.0).unit("komad").build()
        ));

        hleb.getSteps().addAll(List.of(
                PreparationStep.builder()
                        .recipe(hleb)
                        .stepOrder(1)
                        .title("Priprema testa")
                        .description("Pomešati brašno, jaja i mleko dok se masa ne sjedini.")
                        .preparationType(PreparationType.BEZ_TERMICKE_OBRADE)
                        .durationMinutes(5)
                        .build(),
                PreparationStep.builder()
                        .recipe(hleb)
                        .stepOrder(2)
                        .title("Odmaranje testa")
                        .description("Ostaviti testo da odstoji 20 minuta.")
                        .preparationType(PreparationType.BEZ_TERMICKE_OBRADE)
                        .durationMinutes(20)
                        .build(),
                PreparationStep.builder()
                        .recipe(hleb)
                        .stepOrder(3)
                        .title("Pečenje hleba")
                        .description("Podmazati pleh i peći 25 minuta na 200 stepeni.")
                        .preparationType(PreparationType.PECENJE)
                        .durationMinutes(25)
                        .build()
        ));
        recipeRepository.save(hleb);

        Recipe palacinke = Recipe.builder()
                .title("Kremaste proteinske palačinke sa kikirikijem")
                .story("Brzi doručak posle treninga.")
                .mealType("doručak")
                .dishType("palačinke")
                .dietType("vegetarijanska")
                .defaultPortions(2)
                .totalDurationMinutes(20)
                .mainImageUrl("https://images.unsplash.com/photo-1528207776546-365bb710ee93?w=600")
                .country("Srbija")
                .region("Vojvodina")
                .city("Novi Sad")
                .originLatitude(45.2671)
                .originLongitude(19.8335)
                .author(milana)
                .authorRegion(milana.getRegion())
                .averageRating(4.9)
                .ratingsCount(8)
                .createdAt(LocalDateTime.now().minusDays(1))
                .allergens(Set.of(gluten, kikiriki))
                .build();

        palacinke.getIngredients().addAll(List.of(
                RecipeIngredient.builder().recipe(palacinke).ingredient(brasno).quantity(150.0).unit("gram").build(),
                RecipeIngredient.builder().recipe(palacinke).ingredient(kikirikiPuter).quantity(40.0).unit("gram").build()
        ));

        palacinke.getSteps().addAll(List.of(
                PreparationStep.builder()
                        .recipe(palacinke)
                        .stepOrder(1)
                        .title("Mešanje smese")
                        .description("Sjediniti brašno sa vodom u glatku smesu.")
                        .preparationType(PreparationType.BEZ_TERMICKE_OBRADE)
                        .durationMinutes(5)
                        .build(),
                PreparationStep.builder()
                        .recipe(palacinke)
                        .stepOrder(2)
                        .title("Prženje palačinki")
                        .description("Peći na tiganju po 2 minuta sa svake strane i premazati kikiriki puterom.")
                        .preparationType(PreparationType.PRZENJE)
                        .durationMinutes(15)
                        .build()
        ));
        recipeRepository.save(palacinke);

        Recipe corba = Recipe.builder()
                .title("Šumadijska čorba")
                .story("Tradicionalna okrepljujuća čorba.")
                .mealType("ručak")
                .dishType("supa")
                .dietType("mrsna")
                .defaultPortions(6)
                .totalDurationMinutes(45)
                .mainImageUrl("https://images.unsplash.com/photo-1547592166-23ac45744acd?w=600")
                .country("Srbija")
                .region("Šumadija")
                .city("Kragujevac")
                .originLatitude(44.0128)
                .originLongitude(20.9114)
                .author(marko)
                .authorRegion(marko.getRegion())
                .averageRating(4.5)
                .ratingsCount(5)
                .createdAt(LocalDateTime.now().minusDays(12))
                .allergens(Set.of(gluten))
                .build();

        corba.getIngredients().addAll(List.of(
                RecipeIngredient.builder().recipe(corba).ingredient(brasno).quantity(50.0).unit("gram").build(),
                RecipeIngredient.builder().recipe(corba).ingredient(so).quantity(null).unit("po ukusu").build()
        ));

        corba.getSteps().add(
                PreparationStep.builder()
                        .recipe(corba)
                        .stepOrder(1)
                        .title("Kuvanje na tihoj vatri")
                        .description("Kuvati sve sastojke 45 minuta.")
                        .preparationType(PreparationType.KUVANJE)
                        .durationMinutes(45)
                        .build()
        );
        recipeRepository.save(corba);
    }
}