package com.anton.shell;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.NoSuchElementException;

import com.anton.core.auth.Session;
import com.anton.core.model.Market;
import com.anton.core.model.User;
import com.anton.core.repository.MarketEntryRepository;
import com.anton.core.repository.MarketRepository;
import com.anton.core.repository.UserRepository;
import com.anton.core.auth.CurrentSession;
import com.anton.market.service.MarketService;
import com.anton.trading.service.PokemonTradingService;
import com.anton.ui.TextUIInterface;
import org.springframework.test.context.ActiveProfiles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(classes = {com.anton.ShellUiApplication.class})
@ActiveProfiles("test")
@Transactional
class MarketCommandIntegrationTest {

    @Autowired
    private MarketRepository marketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MarketEntryRepository marketEntryRepository;

    @Autowired
    private MarketService marketService;

    @Autowired
    private PokemonTradingService pokemonTradingService;

    @Autowired
    private TextUIInterface textUI;

    @Autowired
    private CurrentSession currentSession;

    private MarketCommand marketCommand;

    @BeforeEach
    void setUp() {
        marketEntryRepository.deleteAll();
        marketRepository.deleteAll();
        userRepository.deleteAll();

        User testUser = new User("testuser");
        testUser = userRepository.save(testUser);
        Session session = new Session(testUser.getUsername());
        currentSession.set(session);

        marketCommand = new MarketCommand(marketService, pokemonTradingService, textUI);
    }

    @Test
    void listMarkets_shouldReturnEmptyMessage_whenNoMarketsExist() {
        String result = marketCommand.listMarkets();

        assertThat(result).contains("No markets available.");
    }

    @Test
    void listMarkets_shouldReturnMarketsList_whenMarketsExist() {
        Market market1 = new Market("Pokemon Center");
        Market market2 = new Market("Battle Frontier");
        marketRepository.save(market1);
        marketRepository.save(market2);

        String result = marketCommand.listMarkets();

        assertThat(result).contains("Markets");
        assertThat(result).contains("Pokemon Center");
        assertThat(result).contains("Battle Frontier");
    }

    @Test
    void availableStocksForMarket_shouldReturnEmptyMessage_whenNoStocksAvailable() {
        Market market = new Market("Pokemon Center");
        marketRepository.save(market);

        String result = marketCommand.availableStocksForMarket("Pokemon Center");

        assertThat(result).contains("No available stocks in this market for: Pokemon Center");
    }

    @Test
    void availableStocksForMarket_shouldThrow_whenMarketDoesNotExist() {
        String nonExistentMarket = "NonExistentMarket";

        var ex = assertThrows(NoSuchElementException.class,
            () -> marketCommand.availableStocksForMarket(nonExistentMarket));

        assertThat(ex).hasMessageContaining("No market found with name: " + nonExistentMarket);
    }

    @Test
    void buyPokemon_shouldThrow_whenMarketDoesNotExist() {
        String nonExistentMarket = "NonExistentMarket";
        String itemName = "Pikachu";
        int quantity = 1;

        var ex = assertThrows(NoSuchElementException.class,
            () -> marketCommand.buyPokemon(nonExistentMarket, itemName, quantity));

        assertThat(ex).hasMessageContaining("No market found with name: " + nonExistentMarket);
    }

    @Test
    void helpBuyPokemon_shouldReturnHelpText() {
        String result = marketCommand.helpBuyPokemon();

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
