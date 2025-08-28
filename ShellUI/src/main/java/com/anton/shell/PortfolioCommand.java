package com.anton.shell;

import com.anton.core.auth.CurrentSession;
import com.anton.core.model.Portfolio;
import com.anton.core.model.PortfolioEntry;
import com.anton.core.model.User;
import com.anton.dto.PokemonStock;
import com.anton.market.service.PokemonTradingService;
import com.anton.portfolio.service.PortfolioEntryService;
import com.anton.portfolio.service.PortfolioService;
import com.anton.service.UserService;
import com.anton.ui.TextUI;
import lombok.RequiredArgsConstructor;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;

import java.util.List;

@ShellComponent
@RequiredArgsConstructor
public class PortfolioCommand
{
    private final PortfolioService portfolioService;
    private final PortfolioEntryService portfolioEntryService;
    private final UserService userService;
    private final PokemonTradingService pokemonTradingService;
    private final TextUI textUI;
    private final CurrentSession currentSession;

    @ShellMethod(key = "help-portfolio", value = "Show help information about a user's portfolio")
    public String helpPortfolio() {
        StringBuilder help = new StringBuilder();
        help.append("Portfolio Commands:\n");
        help.append("1. view-portfolio - View your current portfolio.\n");
        help.append("2. add-asset - Add an asset to your portfolio.\n");
        help.append("3. remove-asset - Remove an asset from your portfolio.\n");
        help.append("4. portfolio-value - Check the total value of your portfolio.\n");
        help.append("5. help-portfolio - Show this help information.\n");
        return help.toString();
    }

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
