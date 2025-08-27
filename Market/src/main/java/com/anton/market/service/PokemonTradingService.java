package com.anton.market.service;

import com.anton.core.model.MarketEntry;
import com.anton.core.model.Pokemon;
import com.anton.core.repository.MarketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
public class PokemonTradingService implements TradingService
{
    private final PokemonService pokemonService;
    private final MarketRepository marketRepository;
    private final MarketEntryService marketEntryService;

    public String availableStocksForMarket(String name)
    {

        Iterable<MarketEntry> entries = getAvailableStocks(name);
        String result = StreamSupport.stream(entries.spliterator(), false)
            .collect(Collectors.groupingBy(
                MarketEntry::getItemKey,
                Collectors.summingInt(MarketEntry::getQuantity)))
            .entrySet().stream()
            .map(e -> {
                Pokemon p = pokemonService.getPokemon(e.getKey());
                String label = (p != null ? p.getName() : String.valueOf(e.getKey()));
                return label + " x" + e.getValue();
            })
            .collect(Collectors.joining(System.lineSeparator()));

        return result.isEmpty() ? "No available stocks in market: " + name : result;

    }

    private Iterable<MarketEntry> getAvailableStocks(String name) {
        return Optional.ofNullable(marketRepository.findByName(name))
            .flatMap(list -> list.stream().findFirst())
            .map(marketEntryService::getMarketEntries)
            .orElseThrow(() -> new NoSuchElementException(
                "No market found with name: " + name));
    }

}
