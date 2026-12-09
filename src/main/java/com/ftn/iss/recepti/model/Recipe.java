package com.ftn.iss.recepti.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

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

    @Column(length = 2000)
    private String story;

    @Column(name = "meal_type")
    private String mealType;

    @Column(name = "dish_type")
    private String dishType;

    @Column(name = "diet_type")
    private String dietType;

    @Column(name = "servings", nullable = false)
    @Builder.Default
    private Integer defaultPortions = 2;

    @Column(name = "total_prep_time_minutes", nullable = false)
    @Builder.Default
    private Integer totalDurationMinutes = 30;

    @Column(name = "main_image_url")
    private String mainImageUrl;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recipe_additional_images", joinColumns = @JoinColumn(name = "recipe_id"))
    @Column(name = "image_url")
    @Builder.Default
    private List<String> additionalImages = new ArrayList<>();

    @Column(name = "video_url")
    private String videoUrl;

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

    @Column(name = "average_rating", nullable = false)
    @Builder.Default
    private double averageRating = 0.0;

    @Column(name = "ratings_count", nullable = false)
    @Builder.Default
    private int ratingsCount = 0;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "recipe_allergens",
            joinColumns = @JoinColumn(name = "recipe_id"),
            inverseJoinColumns = @JoinColumn(name = "allergen_id")
    )
    @Builder.Default
    private Set<Allergen> allergens = new HashSet<>();

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<RecipeIngredient> ingredients = new ArrayList<>();

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("stepOrder ASC")
    @Builder.Default
    private List<PreparationStep> steps = new ArrayList<>();

    @PrePersist
    private void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.authorRegion == null && this.author != null) {
            this.authorRegion = this.author.getRegion() != null ? this.author.getRegion() : "";
        }
        if (this.defaultPortions == null) {
            this.defaultPortions = 2;
        }
        if (this.totalDurationMinutes == null) {
            this.totalDurationMinutes = 30;
        }
    }

    // Alias getteri/setteri za kompatibilnost sa KT1 servisima
    @JsonIgnore
    public Integer getServings() {
        return defaultPortions;
    }

    public void setServings(Integer servings) {
        this.defaultPortions = servings;
    }

    @JsonIgnore
    public Integer getTotalPrepTimeMinutes() {
        return totalDurationMinutes;
    }

    public void setTotalPrepTimeMinutes(Integer totalPrepTimeMinutes) {
        this.totalDurationMinutes = totalPrepTimeMinutes;
    }
}