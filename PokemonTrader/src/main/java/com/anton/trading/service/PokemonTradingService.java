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
import com.anton.trading.exception.InvalidPokemonParameterException;
import com.anton.trading.exception.PokemonNotFoundException;
import com.anton.trading.exception.PokemonTradingException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.StreamSupport;

import jakarta.transaction.Transactional;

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

    /**
     * Buys a Pokemon from a market.
     *
     * @param marketName the name of the market to buy from
     * @param itemName the name of the Pokemon to buy
     * @param quantity the quantity to buy
     * @return a PokemonStock representing the purchased Pokemon and quantity
     * @throws InvalidPokemonParameterException if any parameter is invalid
     * @throws PokemonTradingException if there's an issue with the trading process
     */
    @Transactional
    public PokemonStock buyItemFromMarket(String marketName, String itemName, int quantity) {

        Optional.ofNullable(marketName)
            .filter(name -> !name.isBlank())
            .orElseThrow(() -> new InvalidPokemonParameterException("Market name cannot be null or empty"));

        Optional.ofNullable(itemName)
            .filter(name -> !name.isBlank())
            .orElseThrow(() -> new InvalidPokemonParameterException("Item name cannot be null or empty"));

        if (quantity <= 0) {
            throw new InvalidPokemonParameterException("Quantity must be greater than zero: " + quantity);
        }

        Market market = marketService.getMarketByName(marketName);

        Pokemon pokemon = pokemonService.getPokemonByName(itemName);

        MarketEntry entry = Optional.ofNullable(
                marketEntryService.getMarketEntriesForPokemon(market, pokemon.getId()))
            .orElseThrow(() -> new PokemonTradingException("No market entries found for Pokémon: " + itemName));

        // This should throw a domain exception like InsufficientStockException if not enough quantity
        marketEntryService.sellMarketEntry(entry, quantity);

        Portfolio portfolio = Optional.ofNullable(portfolioService.getCurrentUserPortfolio())
            .orElseThrow(() -> new PokemonTradingException("Current user portfolio not found"));

        double cost = entry.getPrice() * quantity;
        double currentBalance = portfolio.getBalance();

        if (currentBalance < cost) {
            throw new PokemonTradingException("Insufficient balance to buy items. Current balance: "
                + (currentBalance - cost));
        }

        double newBalance = currentBalance - cost;

        portfolioEntryService.addToPortfolio(portfolio, pokemon.getId(), quantity);

        // Update the balance after the purchase
        portfolioService.updateBalance(portfolio, newBalance);

        return new PokemonStock(pokemon, quantity, entry.getPrice());
    }

    /**
     * Gets a list of Pokemon stocks from portfolio entries.
     *
     * @param entries the portfolio entries to convert to Pokemon stocks
     * @return a list of PokemonStock objects
     * @throws InvalidPokemonParameterException if entries is null
     * @throws PokemonTradingException if there's an issue with the conversion process
     */
    public List<PokemonStock> portfolioStocks(Iterable<PortfolioEntry> entries) {
        if (entries == null) {
            throw new InvalidPokemonParameterException("Portfolio entries cannot be null");
        }

        try {
            if (!entries.iterator().hasNext()) {
                return Collections.emptyList();
            }

            return getPokemonPortfolioStocks(entries);
        } catch (Exception e) {
            if (e instanceof InvalidPokemonParameterException || e instanceof PokemonTradingException) {
                throw e;
            }
            throw new PokemonTradingException("Error processing portfolio stocks: " + e.getMessage());
        }
    }

    /**
     * Gets a list of available Pokemon stocks for a market.
     *
     * @param name the name of the market
     * @return a list of PokemonStock objects
     * @throws InvalidPokemonParameterException if name is null or empty
     * @throws PokemonTradingException if there's an issue with retrieving the stocks
     */
    public List<PokemonStock> availableStocksForMarket(String name)
    {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidPokemonParameterException("Market name cannot be null or empty");
        }

        List<Market> markets = marketRepository.findByName(name);
        if (markets == null || markets.isEmpty()) {
            throw new java.util.NoSuchElementException("No market found with name: " + name);
        }

        Market market = markets.get(0);
        Iterable<MarketEntry> entries = marketEntryService.getMarketEntries(market);

        // Check if entries is empty
        if (!entries.iterator().hasNext()) {
            return Collections.emptyList();
        }

        return getPokemonStocks(entries);
    }

    private List<PokemonStock> getPokemonStocks(Iterable<MarketEntry> entries)
    {
        return StreamSupport.stream(entries.spliterator(), false)
            .filter(Objects::nonNull)
            .map(e -> convertToPokemonStock(e.getItemKey(), e.getQuantity(), e.getPrice())
            ).toList();
    }

    private PokemonStock convertToPokemonStock(long e, int e1, double e2)
    {
        try {
            Pokemon p = pokemonService.getPokemon(e);
            return new PokemonStock(p, e1, e2);
        } catch (PokemonNotFoundException ex) {
            throw new PokemonTradingException("Unknown Pokémon for itemKey: " + e);
        }
    }

    private List<PokemonStock> getPokemonPortfolioStocks(Iterable<PortfolioEntry> entries)
    {
        return StreamSupport.stream(entries.spliterator(), false)
            .filter(Objects::nonNull)
            .map(e -> {
                return convertToPokemonStock(e.getItemKey(), e.getQuantity(), 100);
            })
            .toList();
    }

    /**
     * Gets available market entries for a market.
     *
     * @param name the name of the market
     * @return an Iterable of MarketEntry objects
     * @throws PokemonTradingException if no market is found with the given name
     */
    private Iterable<MarketEntry> getAvailableStocks(String name)
    {
        try {
            return Optional.ofNullable(marketRepository.findByName(name))
                .filter(list -> !list.isEmpty())
                .flatMap(list -> list.stream().findFirst())
                .map(marketEntryService::getMarketEntries)
                .orElseThrow(() -> new java.util.NoSuchElementException("No market found with name: " + name));
        } catch (Exception e) {
            if (e instanceof PokemonTradingException) {
                throw e;
            }
            if (e instanceof java.util.NoSuchElementException) {
                throw e;
            }
            throw new PokemonTradingException("Error getting available stocks: " + e.getMessage());
        }
    }
}
