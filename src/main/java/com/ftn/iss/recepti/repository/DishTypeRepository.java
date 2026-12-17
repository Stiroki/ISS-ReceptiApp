package com.ftn.iss.recepti.repository;

import com.ftn.iss.recepti.model.DishType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DishTypeRepository extends JpaRepository<DishType, Long> {
    Optional<DishType> findByNameIgnoreCase(String name);
}