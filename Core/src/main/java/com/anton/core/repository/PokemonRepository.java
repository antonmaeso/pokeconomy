package com.anton.core.repository;

import com.anton.core.model.Pokemon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PokemonRepository extends JpaRepository<Pokemon, Long> {
    
    // Custom query methods
    List<Pokemon> findByType(String type);
    List<Pokemon> findByLevelGreaterThanEqual(Integer level);
    List<Pokemon> findByPriceLessThanEqual(Double price);
}