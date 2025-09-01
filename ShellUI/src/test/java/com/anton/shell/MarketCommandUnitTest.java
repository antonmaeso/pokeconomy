package com.anton.shell;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.anton.core.model.Market;
import com.anton.dto.PokemonStock;
import com.anton.market.service.MarketService;
import com.anton.trading.service.PokemonTradingService;
import com.anton.ui.TextUIInterface;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class MarketCommandUnitTest {

    @Mock
    private MarketService marketService;

    @Mock
    private PokemonTradingService pokemonTradingService;

    @Mock
    private TextUIInterface textUI;

    @Test
    void listMarkets_returnsFormattedListOfMarkets() {
        // Arrange
        List<Market> markets = List.of(
            new Market(1L, "Kanto Market"),
            new Market(2L, "Johto Market")
        );

        when(marketService.listMarkets()).thenReturn(markets);
        when(textUI.list(
            eq(markets),
            any(),
            eq("Markets"),
            eq("No markets available.")
        )).thenReturn("Kanto Market\nJohto Market");

        MarketCommand cmd = new MarketCommand(marketService, pokemonTradingService, textUI);

        // Act
        String result = cmd.listMarkets();

        // Assert
        verify(marketService).listMarkets();
        verify(textUI).list(
            eq(markets),
            any(),
            eq("Markets"),
            eq("No markets available.")
        );

        assertThat(result).isEqualTo("Kanto Market\nJohto Market");
    }

    @Test
    void availableStocksForMarket_returnsFormattedListOfStocks() {
        // Arrange
        String marketName = "Kanto Market";
        List<PokemonStock> stocks = List.of(
            new PokemonStock(new com.anton.core.model.Pokemon(1L, "Pikachu", "Electric", 10, 0L), 10, 100),
            new PokemonStock(new com.anton.core.model.Pokemon(2L, "Charizard", "Fire", 50, 0L), 5, 500)
        );

        when(pokemonTradingService.availableStocksForMarket(marketName)).thenReturn(stocks);
        when(textUI.list(
            eq(stocks),
            any(),
            eq("Available Stocks in Market: " + marketName),
            eq("No available stocks in this market for: " + marketName)
        )).thenReturn("Pokemon: Pikachu (ID: 1), Quantity: 10\nPokemon: Charizard (ID: 2), Quantity: 5");

        MarketCommand cmd = new MarketCommand(marketService, pokemonTradingService, textUI);

        // Act
        String result = cmd.availableStocksForMarket(marketName);

        // Assert
        verify(pokemonTradingService).availableStocksForMarket(marketName);
        verify(textUI).list(
            eq(stocks),
            any(),
            eq("Available Stocks in Market: " + marketName),
            eq("No available stocks in this market for: " + marketName)
        );

        assertThat(result).isEqualTo("Pokemon: Pikachu (ID: 1), Quantity: 10\nPokemon: Charizard (ID: 2), Quantity: 5");
    }

    @Test
    void buyPokemon_returnsSuccessMessage() {
        // Arrange
        String marketName = "Kanto Market";
        String itemName = "Pikachu";
        int quantity = 3;

        PokemonStock stock = new PokemonStock(new com.anton.core.model.Pokemon(1L, "Pikachu", "Electric", 10, 0L), 3,
            100);

        when(pokemonTradingService.buyItemFromMarket(marketName, itemName, quantity)).thenReturn(stock);
        when(textUI.success(
            eq("Successfully bought %d of %s (ID: %d) price per unit %.2f from market %s. "),
            eq(3),
            eq("Pikachu"),
            eq(1L),
            eq(100.0),
            eq(marketName)
        )).thenReturn("Successfully bought 3 of Pikachu (ID: 1) price per unit 100.00 from market Kanto Market.");

        MarketCommand cmd = new MarketCommand(marketService, pokemonTradingService, textUI);

        // Act
        String result = cmd.buyPokemon(marketName, itemName, quantity);

        // Assert
        verify(pokemonTradingService).buyItemFromMarket(marketName, itemName, quantity);
        verify(textUI).success(
            eq("Successfully bought %d of %s (ID: %d) price per unit %.2f from market %s. "),
            eq(3),
            eq("Pikachu"),
            eq(1L),
            eq(100.0),
            eq(marketName)
        );

        assertThat(result).isEqualTo("Successfully bought 3 of Pikachu (ID: 1) price per unit 100.00 from market Kanto Market.");
    }

    @Test
    void helpBuyPokemon_returnsHelpText() {
        // Arrange
        MarketCommand cmd = new MarketCommand(marketService, pokemonTradingService, textUI);

        // Act
        String result = cmd.helpBuyPokemon();

        // Assert
        assertThat(result).contains("How to buy a Pokemon:");

        // Check for prerequisites section
        assertThat(result).contains("Prerequisites:");
        assertThat(result).contains("You must be logged in");
        assertThat(result).contains("user create-user <username>");
        assertThat(result).contains("user login <username>");
        assertThat(result).contains("You must have a portfolio");
        assertThat(result).contains("portfolio create-portfolio");

        // Check for buying process section
        assertThat(result).contains("Buying process:");
        assertThat(result).contains("market list-markets");
        assertThat(result).contains("market available-stocks-for-a-market <market-name>");
        assertThat(result).contains("market buy-pokemon <market-name> <pokemon-name> <quantity>");
        assertThat(result).contains("portfolio view-portfolio");
    }
}
