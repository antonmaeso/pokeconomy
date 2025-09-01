package com.anton.market.service;

import com.anton.core.model.Market;
import com.anton.core.model.MarketEntry;
import com.anton.core.repository.MarketEntryRepository;
import com.anton.market.exception.MarketEntryException;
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

    public void populateMarket(Market market, long itemid, int itemsCount, double priceForItem)
    {
        if (market == null) {
            throw new MarketEntryException("Market cannot be null");
        }
        if (itemid < 0) {
            throw new MarketEntryException("Item ID cannot be negative");
        }
        if (itemsCount <= 0) {
            throw new MarketEntryException("Items count must be greater than zero");
        }
        if (priceForItem <= 0) {
            throw new MarketEntryException("Price must be greater than zero");
        }
        MarketEntry marketEntry = new MarketEntry(market, itemid, itemsCount, priceForItem);
        marketEntryRepository.save(marketEntry);
    }

    public Iterable<MarketEntry> getMarketEntries(Market market) {
        if (market == null) {
            throw new MarketEntryException("Market cannot be null");
        }
        return marketEntryRepository.findByMarket(market);
    }

    public MarketEntry getMarketEntriesForPokemon(Market market, Long id) {
        if (market == null) {
            throw new MarketEntryException("Market cannot be null");
        }
        if (id == null) {
            throw new MarketEntryException("Pokemon id cannot be null");
        }
        return Optional.ofNullable(marketEntryRepository.findByMarketAndId(market, id))
            .filter(list -> !list.isEmpty())
            .map(list -> list.get(0))
            .orElseThrow(() -> new MarketEntryException("No market entries found for market: " + market.getName() + " and pokemon id: " + id));
    }

    public void sellMarketEntry(MarketEntry marketEntry, int quantitySold) {
        if (marketEntry == null) {
            throw new MarketEntryException("Market entry cannot be null");
        }
        if (quantitySold <= 0) {
            throw new MarketEntryException("Quantity sold must be greater than zero");
        }
        int marketQuantity = marketEntry.getQuantity();
        if (marketQuantity < quantitySold) {
            throw new MarketEntryException("Not enough stock available to sell. Available: " + marketEntry.getQuantity() + ", Requested: " + quantitySold);
        }
        marketEntry.setQuantity(marketQuantity - quantitySold);
        marketEntryRepository.save(marketEntry);
    }

}
