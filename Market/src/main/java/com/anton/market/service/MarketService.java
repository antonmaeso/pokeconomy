package com.anton.market.service;

import com.anton.core.model.Market;
import com.anton.core.repository.MarketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MarketService
{

    private final MarketRepository marketRepository;

    public Market createMarket( Market market )
    {
        return marketRepository.save(market);
    }

    public List<Market> listMarkets() {
        return marketRepository.findAll();
    }

    public Market getMarketByName(String name) {
        return Optional.ofNullable(marketRepository.findByName(name))
            .filter(list -> !list.isEmpty())
            .map(list -> list.get(0))
            .orElseThrow(() -> new NoSuchElementException("No market found with name: " + name));
    }
}
