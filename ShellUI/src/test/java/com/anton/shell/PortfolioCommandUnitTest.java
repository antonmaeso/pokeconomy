package com.anton.shell;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.anton.core.auth.CurrentSession;
import com.anton.core.auth.Session;
import com.anton.core.model.Portfolio;
import com.anton.core.model.PortfolioEntry;
import com.anton.core.model.User;
import com.anton.dto.PokemonStock;
import com.anton.portfolio.service.PortfolioEntryServiceInterface;
import com.anton.portfolio.service.PortfolioServiceInterface;
import com.anton.service.UserServiceInterface;
import com.anton.trading.service.PokemonTradingService;
import com.anton.ui.TextUIInterface;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class PortfolioCommandUnitTest {

    @Mock
    private PortfolioServiceInterface portfolioService;

    @Mock
    private PortfolioEntryServiceInterface portfolioEntryService;

    @Mock
    private UserServiceInterface userService;

    @Mock
    private PokemonTradingService pokemonTradingService;

    @Mock
    private TextUIInterface textUI;

    @Mock
    private CurrentSession currentSession;

    @Test
    void viewPortfolio_returnsFormattedListOfPortfolioEntries() {
        // Arrange
        Portfolio portfolio = new Portfolio();
        portfolio.setId(1L);
        portfolio.setBalance(1000.0);

        List<PortfolioEntry> entries = List.of(
            new PortfolioEntry(portfolio, 1L, 5),
            new PortfolioEntry(portfolio, 2L, 2)
        );

        List<PokemonStock> stocks = List.of(
            new PokemonStock(new com.anton.core.model.Pokemon(1L, "Pikachu", "Electric", 10, 0L), 5, 100),
            new PokemonStock(new com.anton.core.model.Pokemon(2L, "Charizard", "Fire", 50, 0L), 2, 100)
        );

        when(portfolioService.getCurrentUserPortfolio()).thenReturn(portfolio);
        when(portfolioEntryService.getPortfolioEntries(portfolio)).thenReturn(entries);
        when(pokemonTradingService.portfolioStocks(entries)).thenReturn(stocks);
        when(textUI.list(
            eq(stocks),
            any(),
            eq("Your Portfolio (Balance: 1000.0)"),
            eq("Your portfolio is empty (Balance: 1000.0)")
        )).thenReturn("Pokemon: Pikachu (ID: 1), Quantity: 5\nPokemon: Charizard (ID: 2), Quantity: 2");

        PortfolioCommand cmd = new PortfolioCommand(portfolioService, portfolioEntryService, userService, 
                                                   pokemonTradingService, textUI, currentSession);

        // Act
        String result = cmd.viewPortfolio();

        // Assert
        verify(portfolioService).getCurrentUserPortfolio();
        verify(portfolioEntryService).getPortfolioEntries(portfolio);
        verify(pokemonTradingService).portfolioStocks(entries);
        verify(textUI).list(
            eq(stocks),
            any(),
            eq("Your Portfolio (Balance: 1000.0)"),
            eq("Your portfolio is empty (Balance: 1000.0)")
        );

        assertThat(result).isEqualTo("Pokemon: Pikachu (ID: 1), Quantity: 5\nPokemon: Charizard (ID: 2), Quantity: 2");
    }

    @Test
    void createPortfolio_returnsSuccessMessage() {
        // Arrange
        Session session = new Session("ash");
        User user = new User(1L, "ash");
        Portfolio portfolio = new Portfolio();
        portfolio.setId(1L);
        portfolio.setUserId(1L);

        when(currentSession.require()).thenReturn(session);
        when(userService.get("ash")).thenReturn(user);
        when(portfolioService.createPortfolioForUser(1L)).thenReturn(portfolio);
        when(textUI.success(eq("Portfolio created successfully: %s"), eq(portfolio)))
            .thenReturn("Portfolio created successfully: Portfolio(id=1, userId=1)");

        PortfolioCommand cmd = new PortfolioCommand(portfolioService, portfolioEntryService, userService, 
                                                   pokemonTradingService, textUI, currentSession);

        // Act
        String result = cmd.createPortfolio();

        // Assert
        InOrder inOrder = inOrder(currentSession, userService, portfolioService, textUI);
        inOrder.verify(currentSession).require();
        inOrder.verify(userService).get("ash");
        inOrder.verify(portfolioService).createPortfolioForUser(1L);
        inOrder.verify(textUI).success(eq("Portfolio created successfully: %s"), eq(portfolio));

        assertThat(result).isEqualTo("Portfolio created successfully: Portfolio(id=1, userId=1)");
    }
}
