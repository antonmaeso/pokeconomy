package com.anton.portfolio.service;

import com.anton.core.auth.CurrentSession;
import com.anton.core.auth.Session;
import com.anton.core.model.Portfolio;
import com.anton.core.model.User;
import com.anton.core.repository.PortfolioRepository;
import com.anton.core.repository.UserRepository;
import com.anton.exception.PortfolioAlreadyExistsException;
import com.anton.exception.PortfolioNotFoundException;
import com.anton.exception.UserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortfolioServiceTest {

    @Mock
    private PortfolioRepository portfolioRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CurrentSession currentSession;

    @InjectMocks
    private PortfolioService portfolioService;

    private User testUser;
    private Portfolio testPortfolio;
    private Session testSession;
    private static final String TEST_USERNAME = "testuser";
    private static final Long TEST_USER_ID = 1L;

    @BeforeEach
    void setUp() {
        testUser = new User(TEST_USER_ID, TEST_USERNAME);
        testPortfolio = new Portfolio();
        testPortfolio.setId(1L);
        testPortfolio.setUserId(TEST_USER_ID);
        testSession = new Session(TEST_USERNAME);
    }

    @Test
    void getCurrentUserPortfolio_ExistingPortfolio_ReturnsPortfolio() {
        // Arrange
        when(currentSession.require()).thenReturn(testSession);
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));
        when(portfolioRepository.findByUserId(TEST_USER_ID)).thenReturn(Optional.of(testPortfolio));

        // Act
        Portfolio result = portfolioService.getCurrentUserPortfolio();

        // Assert
        assertNotNull(result);
        assertEquals(TEST_USER_ID, result.getUserId());
        verify(currentSession).require();
        verify(userRepository).findByUsername(TEST_USERNAME);
        verify(portfolioRepository).findByUserId(TEST_USER_ID);
    }

    @Test
    void getCurrentUserPortfolio_NoPortfolio_ThrowsPortfolioNotFoundException() {
        // Arrange
        when(currentSession.require()).thenReturn(testSession);
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));
        when(portfolioRepository.findByUserId(TEST_USER_ID)).thenReturn(Optional.empty());

        // Act & Assert
        PortfolioNotFoundException exception = assertThrows(PortfolioNotFoundException.class, () -> {
            portfolioService.getCurrentUserPortfolio();
        });

        assertEquals("Portfolio not found for user: " + TEST_USERNAME, exception.getMessage());
        verify(currentSession).require();
        verify(userRepository).findByUsername(TEST_USERNAME);
        verify(portfolioRepository).findByUserId(TEST_USER_ID);
    }

    @Test
    void getCurrentUserPortfolio_UserNotFound_ThrowsPortfolioNotFoundException() {
        // Arrange
        when(currentSession.require()).thenReturn(testSession);
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.empty());

        // Act & Assert
        PortfolioNotFoundException exception = assertThrows(PortfolioNotFoundException.class, () -> {
            portfolioService.getCurrentUserPortfolio();
        });

        assertEquals("Portfolio not found for user: " + TEST_USERNAME, exception.getMessage());
        verify(currentSession).require();
        verify(userRepository).findByUsername(TEST_USERNAME);
        verify(portfolioRepository, never()).findByUserId(any());
    }

    @Test
    void createPortfolioForUser_ValidUserId_CreatesPortfolio() {
        // Arrange
        when(portfolioRepository.findByUserId(TEST_USER_ID)).thenReturn(Optional.empty());
        when(currentSession.isPresent()).thenReturn(true);
        when(portfolioRepository.save(any(Portfolio.class))).thenReturn(testPortfolio);

        // Act
        Portfolio result = portfolioService.createPortfolioForUser(TEST_USER_ID);

        // Assert
        assertNotNull(result);
        assertEquals(TEST_USER_ID, result.getUserId());
        verify(portfolioRepository).findByUserId(TEST_USER_ID);
        verify(currentSession).isPresent();
        verify(portfolioRepository).save(any(Portfolio.class));
    }

    @Test
    void createPortfolioForUser_PortfolioAlreadyExists_ThrowsPortfolioAlreadyExistsException() {
        // Arrange
        when(portfolioRepository.findByUserId(TEST_USER_ID)).thenReturn(Optional.of(testPortfolio));

        // Act & Assert
        PortfolioAlreadyExistsException exception = assertThrows(PortfolioAlreadyExistsException.class, () -> {
            portfolioService.createPortfolioForUser(TEST_USER_ID);
        });

        assertEquals("Portfolio already exists for user id: " + TEST_USER_ID, exception.getMessage());
        verify(portfolioRepository).findByUserId(TEST_USER_ID);
        verify(portfolioRepository, never()).save(any(Portfolio.class));
    }

    @Test
    void createPortfolioForUser_NoCurrentSession_ThrowsUserNotFoundException() {
        // Arrange
        when(portfolioRepository.findByUserId(TEST_USER_ID)).thenReturn(Optional.empty());
        when(currentSession.isPresent()).thenReturn(false);

        // Act & Assert
        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> {
            portfolioService.createPortfolioForUser(TEST_USER_ID);
        });

        assertEquals("User not found: " + TEST_USER_ID, exception.getMessage());
        verify(portfolioRepository).findByUserId(TEST_USER_ID);
        verify(currentSession).isPresent();
        verify(portfolioRepository, never()).save(any(Portfolio.class));
    }
}