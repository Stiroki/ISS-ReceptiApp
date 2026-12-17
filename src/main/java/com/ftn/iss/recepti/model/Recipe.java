package com.ftn.iss.recepti.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "recipes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String story;

    @Column(name = "servings", nullable = false)
    private Integer defaultPortions = 1;

    @Column(name = "total_prep_time_minutes", nullable = false)
    private Integer totalDurationMinutes = 1;

    private String mainImageUrl;

    @ElementCollection(fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "recipe_additional_images", joinColumns = @JoinColumn(name = "recipe_id"))
    @Column(name = "image_url")
    private List<String> additionalImages = new ArrayList<>();

    private String videoUrl;

    private String country;
    private String region;
    private String city;
    private Double originLatitude;
    private Double originLongitude;

    @Column(nullable = false)
    private Double averageRating = 0.0;

    @Column(nullable = false)
    private Integer ratingsCount = 0;

    @Column(name = "origin_country")
    private String country;

    @Column(name = "origin_region")
    private String region;

    @Column(name = "origin_city")
    private String city;

    @Column(name = "origin_latitude")
    private Double originLatitude;

    @Column(name = "origin_longitude")
    private Double originLongitude;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(name = "author_region", nullable = false)
    private String authorRegion;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(nullable = false)
    private String authorRegion;

    @ManyToOne
    @JoinColumn(name = "meal_type_id")
    private MealType mealType;

    @ManyToOne
    @JoinColumn(name = "dish_type_id")
    private DishType dishType;

    @ManyToOne
    @JoinColumn(name = "diet_type_id")
    private DietType dietType;

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    private List<RecipeIngredient> ingredients = new ArrayList<>();

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @OrderBy("stepOrder ASC")
    private List<PreparationStep> steps = new ArrayList<>();

    public Recipe() {}

    public void addIngredient(RecipeIngredient ri) {
        ri.setRecipe(this);
        this.ingredients.add(ri);
    }

    public void addStep(PreparationStep step) {
        step.setRecipe(this);
        this.steps.add(step);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getStory() { return story; }
    public void setStory(String story) { this.story = story; }

    public Integer getDefaultPortions() { return defaultPortions; }
    public void setDefaultPortions(Integer defaultPortions) { this.defaultPortions = defaultPortions; }

    public int getServings() { return defaultPortions != null ? defaultPortions : 1; }
    public void setServings(int servings) { this.defaultPortions = servings; }

    public Integer getTotalDurationMinutes() { return totalDurationMinutes; }
    public void setTotalDurationMinutes(Integer totalDurationMinutes) { this.totalDurationMinutes = totalDurationMinutes; }

    public int getTotalPrepTimeMinutes() { return totalDurationMinutes != null ? totalDurationMinutes : 0; }
    public void setTotalPrepTimeMinutes(int totalPrepTimeMinutes) { this.totalDurationMinutes = totalPrepTimeMinutes; }

    public String getMainImageUrl() { return mainImageUrl; }
    public void setMainImageUrl(String mainImageUrl) { this.mainImageUrl = mainImageUrl; }

    public List<String> getAdditionalImages() { return additionalImages; }
    public void setAdditionalImages(List<String> additionalImages) { this.additionalImages = additionalImages; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Double getOriginLatitude() { return originLatitude; }
    public void setOriginLatitude(Double originLatitude) { this.originLatitude = originLatitude; }

    public Double getOriginLongitude() { return originLongitude; }
    public void setOriginLongitude(Double originLongitude) { this.originLongitude = originLongitude; }

    public Double getAverageRating() { return averageRating; }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }

    public Integer getRatingsCount() { return ratingsCount; }
    public void setRatingsCount(Integer ratingsCount) { this.ratingsCount = ratingsCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public User getAuthor() { return author; }
    public void setAuthor(User author) {
        this.author = author;
        if (this.authorRegion == null && author != null) {
            this.authorRegion = author.getRegion() != null ? author.getRegion() : "Srbija";
        }
    }

    public String getAuthorRegion() { return authorRegion; }
    public void setAuthorRegion(String authorRegion) { this.authorRegion = authorRegion; }

    public MealType getMealType() { return mealType; }
    public void setMealType(MealType mealType) { this.mealType = mealType; }

    public DishType getDishType() { return dishType; }
    public void setDishType(DishType dishType) { this.dishType = dishType; }

    public DietType getDietType() { return dietType; }
    public void setDietType(DietType dietType) { this.dietType = dietType; }

    public List<RecipeIngredient> getIngredients() { return ingredients; }
    public void setIngredients(List<RecipeIngredient> ingredients) { this.ingredients = ingredients; }

    public List<PreparationStep> getSteps() { return steps; }
    public void setSteps(List<PreparationStep> steps) { this.steps = steps; }
}