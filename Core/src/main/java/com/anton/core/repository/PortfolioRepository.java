package com.anton.core.repository;

import com.anton.core.model.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long>
{
    Optional<Portfolio> findByUserId(Long userId);
}
