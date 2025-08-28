package com.anton.core.repository;

import com.anton.core.model.Market;
import com.anton.core.model.MarketEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarketEntryRepository extends JpaRepository<MarketEntry, Long> {
    List<MarketEntry> findByMarket(Market market);

    List<MarketEntry> findByMarketAndId(Market market, Long id);
}
