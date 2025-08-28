package com.anton.portfolio.service;

import com.anton.core.model.Portfolio;
import com.anton.core.model.PortfolioEntry;

import java.util.List;

public interface PortfolioEntryServiceInterface
{
    void addToPortfolio(Portfolio portfolio, Long id, int quantity);

    List<PortfolioEntry> getPortfolioEntries(Portfolio portfolio);
}
