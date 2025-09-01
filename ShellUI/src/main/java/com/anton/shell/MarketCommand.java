package com.anton.shell;

import com.anton.core.model.Market;
import com.anton.dto.PokemonStock;
import com.anton.market.service.MarketService;
import com.anton.trading.service.PokemonTradingService;
import com.anton.ui.TextUIInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.shell.command.annotation.Command;

import java.util.List;

@Command(group = "market", description = "Commands to interact with the market")
@RequiredArgsConstructor
public class MarketCommand
{

    private final MarketService marketService;
    private final PokemonTradingService pokemonTradingService;
    private final TextUIInterface textUI;

    @Command(command = "list-markets", description = "list all available markets")
    public String listMarkets()
    {
        return textUI.list(
            marketService.listMarkets(),
            Market::getName,
            "Markets",
            "No markets available.");
    }

    @Command(command = "available-stocks-for-a-market", description = "list all available stocks in the market")
    public String availableStocksForMarket(String name)
    {
        List<PokemonStock> result = pokemonTradingService.availableStocksForMarket(name);
        return textUI.list(
            result,
            ps -> String.format("Pokemon: %s (ID: %d), Quantity: %d, pricePerUnit %.2f", ps.pokemon().getName(),
                ps.pokemon().getId(),
                ps.quantity(), ps.pricePerUnit()),
            "Available Stocks in Market: " + name,
            "No available stocks in this market for: " + name
            );
    }

    @Command(command = "buy-pokemon", description = "buy an item from the market")
    public String buyPokemon(String marketName, String itemName, int quantity)
    {

        PokemonStock stock = pokemonTradingService.buyItemFromMarket(marketName, itemName, quantity);
        return textUI.success("Successfully bought %d of %s (ID: %d) price per unit %.2f from market %s. ",
            stock.quantity(),
            stock.pokemon().getName(),
            stock.pokemon().getId(),
            stock.pricePerUnit(),
            marketName);
    }

}
