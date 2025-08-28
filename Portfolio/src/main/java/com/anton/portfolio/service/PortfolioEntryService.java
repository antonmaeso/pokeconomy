package com.anton.portfolio.service;

import com.anton.core.model.Portfolio;
import com.anton.core.model.PortfolioEntry;
import com.anton.core.repository.PortfolioEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PortfolioEntryService implements PortfolioEntryServiceInterface
{
    private final PortfolioEntryRepository portfolioEntryRepository;

    public void addToPortfolio(Portfolio portfolio, Long id, int quantity) {
        PortfolioEntry entry = portfolioEntryRepository
            .getPortfolioEntriesByPortfolioAndItemKey(portfolio, id)
            .map(e -> {
                e.setQuantity(e.getQuantity() + quantity);
                return e;
            })
            .orElseGet(() -> new PortfolioEntry(portfolio, id, quantity));

        portfolioEntryRepository.save(entry);
    }


    public List<PortfolioEntry> getPortfolioEntries(Portfolio portfolio)
    {
        return portfolioEntryRepository.findByPortfolio(portfolio);
    }
}
