package com.anton.market.service;

import com.anton.core.model.Market;
import com.anton.core.model.MarketEntry;
import com.anton.core.repository.MarketEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional
public class MarketEntryService
{
    private final MarketEntryRepository marketEntryRepository;

    public void populateMarket( Market market, long itemid, int itemsCount )
    {
        MarketEntry marketEntry = new MarketEntry(market, itemid, itemsCount);
        marketEntryRepository.save(marketEntry);
    }

    public Iterable<MarketEntry> getMarketEntries(Market market) {
        return marketEntryRepository.findByMarket(market);
    }
}
