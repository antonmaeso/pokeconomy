package com.anton.shell;

import com.anton.core.auth.CurrentSession;
import com.anton.core.model.Portfolio;
import com.anton.core.model.PortfolioEntry;
import com.anton.core.model.User;
import com.anton.dto.PokemonStock;
import com.anton.portfolio.service.PortfolioEntryServiceInterface;
import com.anton.portfolio.service.PortfolioServiceInterface;
import com.anton.service.UserServiceInterface;
import com.anton.trading.service.PokemonTradingService;
import com.anton.ui.TextUIInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.shell.command.annotation.Command;

import java.util.List;

@Command(group = "portfolio", description = "Commands to interact with the portfolio")
@RequiredArgsConstructor
public class PortfolioCommand
{

    private final PortfolioServiceInterface portfolioService;
    private final PortfolioEntryServiceInterface portfolioEntryService;
    private final UserServiceInterface userService;
    private final PokemonTradingService pokemonTradingService;
    private final TextUIInterface textUI;
    private final CurrentSession currentSession;

    @Command(command = "view-portfolio", description = "View your current portfolio")
    public String viewPortfolio()
    {
        Portfolio portfolio = portfolioService.getCurrentUserPortfolio();
        List<PortfolioEntry> portfolioEntries = portfolioEntryService.getPortfolioEntries(portfolio);
        List<PokemonStock> pokemonPortfolio = pokemonTradingService.portfolioStocks(portfolioEntries);
        Double balance = portfolio.getBalance();
        return textUI.list(
            pokemonPortfolio,
            ps -> String.format(
                "Pokemon: %s (ID: %d), Quantity: %d",
                ps.pokemon().getName(), ps.pokemon().getId(), ps.quantity()
            ),
            "Your Portfolio (Balance: " + balance + ")",
            "Your portfolio is empty (Balance: " + balance + ")\""
        );
    }

    // New-model command: "create-portfolio"
    @Command(command = "create-portfolio", description = "Create a portfolio for the current user")
    public String createPortfolio()
    {
        String userName = currentSession.require().username();
        User user = userService.get(userName);
        Portfolio portfolio = portfolioService.createPortfolioForUser(user.getId());
        return textUI.success("Portfolio created successfully: %s", portfolio);
    }

}
