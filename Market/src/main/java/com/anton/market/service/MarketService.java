package com.anton.market.service;

import com.anton.core.model.Market;
import com.anton.core.model.MarketEntry;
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

    private final MarketEntryService marketEntryService;


    public Market createMarket( Market market )
    {
        return marketRepository.save(market);
    }

    public List<Market> listMarkets() {
        return marketRepository.findAll();
    }

}
