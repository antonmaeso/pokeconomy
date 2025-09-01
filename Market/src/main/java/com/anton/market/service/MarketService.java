package com.anton.market.service;

import com.anton.core.model.Market;
import com.anton.core.repository.MarketRepository;
import com.anton.market.exception.MarketException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MarketService
{

    private final MarketRepository marketRepository;

    public Market createMarket(Market market)
    {
        if (market == null) {
            throw new MarketException("Market cannot be null");
        }
        if (market.getName() == null || market.getName().trim().isEmpty()) {
            throw new MarketException("Market name cannot be null or empty");
        }
        return marketRepository.save(market);
    }

    public List<Market> listMarkets() {
        return marketRepository.findAll();
    }

    public Market getMarketByName(String name) {
        if (name == null) {
            throw new MarketException("Market name cannot be null");
        }
        return Optional.ofNullable(marketRepository.findByName(name))
            .filter(list -> !list.isEmpty())
            .map(list -> list.get(0))
            .orElseThrow(() -> new java.util.NoSuchElementException("No market found with name: " + name));
    }
}
