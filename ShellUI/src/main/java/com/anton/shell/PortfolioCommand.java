package com.anton.shell;

import com.anton.core.auth.CurrentSession;
import com.anton.core.model.Portfolio;
import com.anton.core.model.PortfolioEntry;
import com.anton.core.model.User;
import com.anton.dto.PokemonStock;
import com.anton.trading.service.PokemonTradingService;
import com.anton.portfolio.service.PortfolioEntryServiceInterface;
import com.anton.portfolio.service.PortfolioServiceInterface;
import com.anton.service.UserServiceInterface;
import com.anton.ui.TextUIInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;

import java.util.List;

@ShellComponent
@RequiredArgsConstructor
public class PortfolioCommand
{
    private final PortfolioServiceInterface portfolioService;
    private final PortfolioEntryServiceInterface portfolioEntryService;
    private final UserServiceInterface userService;
    private final PokemonTradingService pokemonTradingService;
    private final TextUIInterface textUI;
    private final CurrentSession currentSession;

    @ShellMethod(key = "view-portfolio", value = "View your current portfolio")
    public String viewPortfolio()
    {
        Portfolio portfolio = portfolioService.getCurrentUserPortfolio();
        List<PortfolioEntry> portfolioEntries = portfolioEntryService.getPortfolioEntries(portfolio);
        List<PokemonStock> pokemonPortfolio = pokemonTradingService.portfolioStocks(portfolioEntries);
        return textUI.list(
            pokemonPortfolio,
            ps -> String.format("Pokemon: %s (ID: %d), Quantity: %d", ps.pokemon().getName(), ps.pokemon().getId(), ps.quantity()),
            "Your Portfolio",
            "Your portfolio is empty."
        );
    }

    @ShellMethod(key = "create-portfolio", value = "Create a portfolio for the current user")
    public String createPortfolio() {
        String userName = currentSession.require().username();
        User user = userService.get(userName);
        Portfolio portfolio = portfolioService.createPortfolioForUser(user.getId());
        return textUI.success("Portfolio created successfully: %s", portfolio);
    }

}
