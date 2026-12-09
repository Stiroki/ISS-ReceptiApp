package com.ftn.iss.recepti.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "ingredients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private IngredientCategory category;

    @Column(name = "default_unit")
    private String defaultUnit;

    @Enumerated(EnumType.STRING)
    @Column(name = "ingredient_type")
    @Builder.Default
    private IngredientType type = IngredientType.GENERIC;

    @Column(nullable = false)
    @Builder.Default
    private boolean branded = false;

    @Column(name = "brand_name")
    private String brandName;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "ingredient_allergens",
            joinColumns = @JoinColumn(name = "ingredient_id"),
            inverseJoinColumns = @JoinColumn(name = "allergen_id")
    )
    @Builder.Default
    private Set<Allergen> allergens = new HashSet<>();

    @PrePersist
    @PreUpdate
    private void syncTypeAndBranded() {
        if (this.type == null) {
            this.type = this.branded ? IngredientType.BRANDED : IngredientType.GENERIC;
        } else {
            this.branded = (this.type == IngredientType.BRANDED);
        }
    }
}