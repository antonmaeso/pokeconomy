package com.anton.portfolio.service;

import com.anton.core.auth.CurrentSession;
import com.anton.core.model.Portfolio;
import com.anton.core.repository.PortfolioRepository;
import com.anton.core.repository.UserRepository;
import com.anton.exception.PortfolioAlreadyExistsException;
import com.anton.exception.PortfolioNotFoundException;
import com.anton.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PortfolioService implements PortfolioServiceInterface
{
    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;
    private final CurrentSession currentSession;

    public Portfolio getCurrentUserPortfolio()
    {
        String username = currentSession.require().username();
        return userRepository.findByUsername(username)
            .flatMap(user -> portfolioRepository.findByUserId(user.getId()))
            .orElseThrow(() -> new PortfolioNotFoundException("Portfolio not found for user: " + username));
    }

    public Portfolio createPortfolioForUser(Long userId)
    {

        portfolioRepository.findByUserId(userId).ifPresent(p -> {
            throw new PortfolioAlreadyExistsException("Portfolio already exists for user id: " + userId);
        });

        if (!currentSession.isPresent()) {
            throw new UserNotFoundException("User not found: " + userId);
        }
        return portfolioRepository.save(new Portfolio(userId, 100.00));
    }

    @Override
    public Portfolio updateBalance(Portfolio portfolio, double newBalance) {
        if (portfolio == null) {
            throw new PortfolioNotFoundException("Portfolio cannot be null");
        }
        portfolio.setBalance(newBalance);
        return portfolioRepository.save(portfolio);
    }

}
