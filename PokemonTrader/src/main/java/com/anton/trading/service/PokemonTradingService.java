package com.anton.trading.service;

import com.anton.core.model.Market;
import com.anton.core.model.MarketEntry;
import com.anton.core.model.Pokemon;
import com.anton.core.model.Portfolio;
import com.anton.core.model.PortfolioEntry;
import com.anton.core.repository.MarketRepository;
import com.anton.dto.PokemonStock;
import com.anton.market.service.MarketEntryService;
import com.anton.market.service.MarketService;
import com.anton.portfolio.service.PortfolioEntryServiceInterface;
import com.anton.portfolio.service.PortfolioServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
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
    private final MarketService marketService;
    private final MarketEntryService marketEntryService;
    private final PortfolioServiceInterface portfolioService;
    private final PortfolioEntryServiceInterface portfolioEntryService;

    public PokemonStock buyItemFromMarket(String marketName, String itemName, int quantity)
    {
        Market market = marketService.getMarketByName(marketName);
        Pokemon pokemon = pokemonService.getPokemonByName(itemName);
        MarketEntry marketEntries = marketEntryService.getMarketEntriesForPokemon(market, pokemon.getId());
        marketEntryService.sellMarketEntry(marketEntries, quantity);
        Portfolio portfolio = portfolioService.getCurrentUserPortfolio();
        portfolioEntryService.addToPortfolio(portfolio, pokemon.getId(), quantity);
        return new PokemonStock(pokemon, quantity);
    }

    public List<PokemonStock> portfolioStocks(Iterable<PortfolioEntry> entries) {
        Map<Long, Integer> totals = StreamSupport.stream(entries.spliterator(), false)
            .collect(Collectors.groupingBy(
                PortfolioEntry::getItemKey,
                Collectors.summingInt(PortfolioEntry::getQuantity)));

        return totals.entrySet().stream()
            .map(e -> {
                Pokemon p = pokemonService.getPokemon(e.getKey());
                if (p == null) {
                    throw new NoSuchElementException("Unknown Pokémon for itemKey: " + e.getKey());
                }
                return new PokemonStock(p, e.getValue());
            })
            .toList();
    }

    public List<PokemonStock> availableStocksForMarket(String name)
    {
        Iterable<MarketEntry> entries = getAvailableStocks(name);

        Map<Long, Integer> totals = StreamSupport.stream(entries.spliterator(), false)
            .collect(Collectors.groupingBy(
                MarketEntry::getItemKey,
                Collectors.summingInt(MarketEntry::getQuantity)));

        return totals.entrySet().stream()
            .map(e -> {
                Pokemon p = pokemonService.getPokemon(e.getKey());
                if (p == null) {
                    throw new NoSuchElementException("Unknown Pokémon for itemKey: " + e.getKey());
                }
                return new PokemonStock(p, e.getValue());
            })
            .toList();
    }

    private Iterable<MarketEntry> getAvailableStocks(String name)
    {
        return Optional.ofNullable(marketRepository.findByName(name))
            .flatMap(list -> list.stream().findFirst())
            .map(marketEntryService::getMarketEntries)
            .orElseThrow(() -> new NoSuchElementException(
                "No market found with name: " + name));
    }

}
