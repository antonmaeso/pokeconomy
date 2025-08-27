package com.anton.shell;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;

@ShellComponent
public class PortfolioCommand
{
    private final PortfolioService portfolioService;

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
        return "View your current portfolio";
    }




}