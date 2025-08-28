package com.anton.market.service;

import com.anton.core.model.Market;
import com.anton.core.model.MarketEntry;
import com.anton.core.repository.MarketEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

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

    public MarketEntry getMarketEntriesForPokemon(Market market, Long id) {
        return Optional.ofNullable(marketEntryRepository.findByMarketAndId(market, id))
            .filter(list -> !list.isEmpty())
            .map(list -> list.get(0))
            .orElseThrow(() -> new RuntimeException("No market entries found for market: " + market.getName() + " and pokemon id: " + id));
    }

    public void sellMarketEntry(MarketEntry marketEntry, int quantitySold) {
        int marketQuantity = marketEntry.getQuantity();
        if (marketQuantity < quantitySold) {
            throw new RuntimeException("Not enough stock available to sell. Available: " + marketEntry.getQuantity() + ", Requested: " + quantitySold);
        }
        marketEntry.setQuantity(marketQuantity - quantitySold);
        marketEntryRepository.save(marketEntry);
    }

}
