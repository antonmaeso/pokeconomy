package com.anton.core.repository;

import com.anton.core.model.Portfolio;
import com.anton.core.model.PortfolioEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioEntryRepository extends JpaRepository<PortfolioEntry, Long>
{
    List<PortfolioEntry> findByPortfolio(Portfolio portfolio);

    Optional<PortfolioEntry> getPortfolioEntriesByPortfolioAndItemKey(Portfolio portfolio, Long itemKey);
}
