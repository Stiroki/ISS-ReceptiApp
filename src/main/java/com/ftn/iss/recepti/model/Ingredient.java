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

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private IngredientType type = IngredientType.GENERIC;

    private String brand;

    @ManyToOne(optional = false)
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

    public Ingredient() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public IngredientType getType() {
        if (type != null) return type;
        return branded ? IngredientType.BRANDED : IngredientType.GENERIC;
    }

    public void setType(IngredientType type) {
        this.type = type != null ? type : IngredientType.GENERIC;
        this.branded = (this.type == IngredientType.BRANDED);
    }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public IngredientCategory getCategory() { return category; }
    public void setCategory(IngredientCategory category) { this.category = category; }
    public String getDefaultUnit() { return defaultUnit; }
    public void setDefaultUnit(String defaultUnit) { this.defaultUnit = defaultUnit; }

    public boolean isBranded() { return branded || type == IngredientType.BRANDED; }
    public void setBranded(boolean branded) {
        this.branded = branded;
        this.type = branded ? IngredientType.BRANDED : IngredientType.GENERIC;
    }

    public Set<Allergen> getAllergens() { return allergens; }
    public void setAllergens(Set<Allergen> allergens) { this.allergens = allergens; }
}