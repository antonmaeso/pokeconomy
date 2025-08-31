package com.anton.portfolio.service;

import com.anton.core.auth.CurrentSession;
import com.anton.core.model.Portfolio;
import com.anton.core.repository.PortfolioRepository;
import com.anton.core.repository.UserRepository;
import com.anton.exception.PortfolioNotFoundException;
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
        if (!currentSession.isPresent()) {
            throw new RuntimeException("No user logged in");
        }
        return portfolioRepository.save(new Portfolio(userId));
    }

}
