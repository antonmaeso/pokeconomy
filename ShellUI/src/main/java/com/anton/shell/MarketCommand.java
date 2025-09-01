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

    @Command(command = "help-buy-pokemon", description = "provides help on how to buy a pokemon")
    public String helpBuyPokemon()
    {
        StringBuilder help = new StringBuilder();
        help.append("How to buy a Pokemon:\n\n");
        help.append("Prerequisites:\n");
        help.append("1. You must be logged in. If you don't have an account, create one:\n");
        help.append("   user create-user <username>\n\n");
        help.append("   If you already have an account, log in:\n");
        help.append("   user login <username>\n\n");
        help.append("2. You must have a portfolio. Create one if you don't have it yet:\n");
        help.append("   portfolio create-portfolio\n\n");
        help.append("Buying process:\n");
        help.append("1. List all available markets using the command:\n");
        help.append("   market list-markets\n\n");
        help.append("2. Choose a market and check available Pokemon stocks:\n");
        help.append("   market available-stocks-for-a-market <market-name>\n\n");
        help.append("3. Buy a Pokemon using the command:\n");
        help.append("   market buy-pokemon <market-name> <pokemon-name> <quantity>\n\n");
        help.append("   Parameters:\n");
        help.append("   - <market-name>: The name of the market where you want to buy the Pokemon\n");
        help.append("   - <pokemon-name>: The name of the Pokemon you want to buy\n");
        help.append("   - <quantity>: The number of Pokemon you want to buy\n\n");
        help.append("4. After purchasing, you can view your portfolio:\n");
        help.append("   portfolio view-portfolio\n");

        return help.toString();
    }

}
