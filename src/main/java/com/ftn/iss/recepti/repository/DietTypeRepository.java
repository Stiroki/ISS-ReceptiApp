package com.ftn.iss.recepti.repository;

import com.ftn.iss.recepti.model.DietType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DietTypeRepository extends JpaRepository<DietType, Long> {
    Optional<DietType> findByNameIgnoreCase(String name);
}