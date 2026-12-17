package com.ftn.iss.recepti.repository;

import com.ftn.iss.recepti.model.MealType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MealTypeRepository extends JpaRepository<MealType, Long> {
    Optional<MealType> findByNameIgnoreCase(String name);
}