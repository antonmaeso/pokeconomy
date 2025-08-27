package com.anton.portfolio.service;

import com.anton.core.auth.CurrentSession;
import com.anton.core.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortfolioService
{
    private final PortfolioRepository portfolioRepository;
    private final CurrentSession currentSession;




}
