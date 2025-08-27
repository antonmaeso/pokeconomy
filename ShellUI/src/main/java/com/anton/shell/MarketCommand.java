package com.anton.shell;

import com.anton.core.model.Market;
import com.anton.core.model.MarketEntry;
import com.anton.core.model.Pokemon;
import com.anton.market.service.MarketService;
import com.anton.market.service.PokemonService;
import com.anton.market.service.PokemonTradingService;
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

    @ShellMethod(key = "list-markets", value = "list all available markets")
    public List<String> listMarkets()
    {
        return marketService.listMarkets().stream().map(Market::getName).toList();
    }

    @ShellMethod(key = "available-stocks-for-a-market", value = "list all available stocks in the market")
    public String availableStocksForMarket(@ShellOption String name)
    {
        String result = pokemonTradingService.availableStocksForMarket(name);
        return result.isEmpty() ? "No available stocks in market: " + name : result;
    }

    @ShellMethod(key = "buy-pokemon", value = "buy a pokemon from the market")
    public String buyPokemon(@ShellOption String marketName, @ShellOption String name, @ShellOption int quantity)
    {
        // check if market has enough quantity of pokemon
        // check if user has enough money
        // remove quantity of pokemon from market
        // add quantity of pokemon to user portfolio

        return "Bought " + quantity + " of Pokemon ID " + name + " from market " + marketName;
    }

}