package com.anton.portfolio.service;

import com.anton.core.model.Portfolio;

public interface PortfolioServiceInterface
{
    Portfolio getCurrentUserPortfolio();

    Portfolio createPortfolioForUser(Long userId);

    Portfolio updateBalance(Portfolio portfolio, double newBalance);
}
