package com.anton.shell;

import com.anton.core.model.Market;
import com.anton.core.model.MarketEntry;
import com.anton.core.model.Pokemon;
import com.anton.dto.PokemonStock;
import com.anton.market.service.MarketService;
import com.anton.market.service.PokemonService;
import com.anton.market.service.PokemonTradingService;
import com.anton.ui.TextUIInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@ShellComponent
@RequiredArgsConstructor
public class MarketCommand
{

    private final MarketService marketService;
    private final PokemonTradingService pokemonTradingService;
    private final TextUIInterface textUI;

    @ShellMethod(key = "list-markets", value = "list all available markets")
    public String listMarkets()
    {
        return textUI.list(
            marketService.listMarkets(),
            Market::getName,
            "Markets",
            "No markets available.");
    }

    @ShellMethod(key = "available-stocks-for-a-market", value = "list all available stocks in the market")
    public String availableStocksForMarket(@ShellOption String name)
    {
        List<PokemonStock> result = pokemonTradingService.availableStocksForMarket(name);
        return textUI.list(
            result,
            ps -> String.format("Pokemon: %s (ID: %d), Quantity: %d", ps.pokemon().getName(), ps.pokemon().getId(), ps.quantity()),
            "Available Stocks in Market: " + name,
            "No available stocks in this market."
            );
    }

    @ShellMethod(key = "buy-pokemon", value = "buy an item from the market")
    public String buyPokemon(@ShellOption String marketName, @ShellOption String itemName, @ShellOption int quantity)
    {

        PokemonStock stock = pokemonTradingService.buyItemFromMarket(marketName, itemName, quantity);
        return textUI.success("Successfully bought %d of %s (ID: %d) from market %s.",
            stock.quantity(),
            stock.pokemon().getName(),
            stock.pokemon().getId(),
            marketName);
    }

}
