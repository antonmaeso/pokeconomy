package com.anton.shell;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.NoSuchElementException;
import java.util.Optional;

import com.anton.core.auth.Session;
import com.anton.core.model.Portfolio;
import com.anton.core.model.User;
import com.anton.core.repository.PortfolioRepository;
import com.anton.core.repository.UserRepository;
import com.anton.core.auth.CurrentSession;
import com.anton.exception.PortfolioAlreadyExistsException;
import com.anton.exception.PortfolioNotFoundException;
import com.anton.portfolio.service.PortfolioEntryServiceInterface;
import com.anton.portfolio.service.PortfolioServiceInterface;
import com.anton.service.UserServiceInterface;
import com.anton.trading.service.PokemonTradingService;
import com.anton.ui.TextUIInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;



@SpringBootTest(classes = {com.anton.ShellUiApplication.class})
@ActiveProfiles("test")
@Transactional
class PortfolioCommandIntegrationTest {

    @Autowired
    private PortfolioRepository portfolioRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CurrentSession currentSession;

    @Autowired
    private PortfolioServiceInterface portfolioService;

    @Autowired
    private PortfolioEntryServiceInterface portfolioEntryService;

    @Autowired
    private UserServiceInterface userService;

    @Autowired
    private PokemonTradingService pokemonTradingService;

    @Autowired
    private TextUIInterface textUI;

    private PortfolioCommand portfolioCommand;

    private User testUser;

    @BeforeEach
    void setUp() {
        portfolioRepository.deleteAll();
        userRepository.deleteAll();

        testUser = new User("testuser");
        testUser = userRepository.save(testUser);
        Session session = new Session(testUser.getUsername());
        currentSession.set(session);

        portfolioCommand = new PortfolioCommand(
            portfolioService,
            portfolioEntryService,
            userService,
            pokemonTradingService,
            textUI,
            currentSession
        );
    }

    @Test
    void createPortfolio_shouldCreatePortfolioInDatabase() {
        String result = portfolioCommand.createPortfolio();

        Optional<Portfolio> savedPortfolio = portfolioRepository.findByUserId(testUser.getId());
        assertThat(savedPortfolio).isPresent();
        assertThat(savedPortfolio.get().getUserId()).isEqualTo(testUser.getId());

        assertThat(result).contains("Portfolio created successfully");
    }


    @Test
    void viewPortfolio_shouldReturnPortfolioContents_whenPortfolioExists() {
        Portfolio portfolio = new Portfolio(testUser.getId(), 100.00);
        portfolioRepository.save(portfolio);

        String result = portfolioCommand.viewPortfolio();

        assertThat(result).contains("Your portfolio is empty (Balance: 100.0)");
    }

    @Test
    void viewPortfolio_shouldThrow_whenPortfolioDoesNotExist() {

        var ex = assertThrows(PortfolioNotFoundException.class,
            () -> portfolioCommand.viewPortfolio());

        assertThat(ex).hasMessageContaining("Portfolio not found for user: testuser");
    }

    @Test
    void createPortfolio_shouldThrow_whenPortfolioAlreadyExists() {
        // Create a portfolio first
        Portfolio portfolio = new Portfolio(testUser.getId(), 100.00);
        portfolioRepository.save(portfolio);

        var ex = assertThrows(PortfolioAlreadyExistsException.class,
            () -> portfolioCommand.createPortfolio());

        assertThat(ex).hasMessageContaining("Portfolio already exists for user");
    }
}
