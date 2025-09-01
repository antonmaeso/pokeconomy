package com.anton.market.service;

import com.anton.core.model.Market;
import com.anton.core.repository.MarketRepository;
import com.anton.market.exception.MarketException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarketServiceTest {

    @Mock
    private MarketRepository marketRepository;

    @InjectMocks
    private MarketService marketService;

    private Market testMarket;
    private static final String TEST_MARKET_NAME = "testMarket";

    @BeforeEach
    void setUp() {
        testMarket = new Market(TEST_MARKET_NAME);
    }

    @Test
    void createMarket_ValidMarket_ReturnsMarket() {
        // Arrange
        when(marketRepository.save(any(Market.class))).thenReturn(testMarket);

        // Act
        Market result = marketService.createMarket(testMarket);

        // Assert
        assertNotNull(result);
        assertEquals(TEST_MARKET_NAME, result.getName());
        verify(marketRepository).save(any(Market.class));
    }

    @Test
    void createMarket_NullMarket_ThrowsMarketException() {
        // Act & Assert
        MarketException exception = assertThrows(MarketException.class, () -> {
            marketService.createMarket(null);
        });

        assertEquals("Market cannot be null", exception.getMessage());
        verify(marketRepository, never()).save(any(Market.class));
    }

    @Test
    void createMarket_NullMarketName_ThrowsMarketException() {
        // Arrange
        Market marketWithNullName = new Market(null);

        // Act & Assert
        MarketException exception = assertThrows(MarketException.class, () -> {
            marketService.createMarket(marketWithNullName);
        });

        assertEquals("Market name cannot be null or empty", exception.getMessage());
        verify(marketRepository, never()).save(any(Market.class));
    }

    @Test
    void createMarket_EmptyMarketName_ThrowsMarketException() {
        // Arrange
        Market marketWithEmptyName = new Market("");

        // Act & Assert
        MarketException exception = assertThrows(MarketException.class, () -> {
            marketService.createMarket(marketWithEmptyName);
        });

        assertEquals("Market name cannot be null or empty", exception.getMessage());
        verify(marketRepository, never()).save(any(Market.class));
    }

    @Test
    void listMarkets_ReturnsAllMarkets() {
        // Arrange
        List<Market> markets = new ArrayList<>();
        markets.add(testMarket);
        when(marketRepository.findAll()).thenReturn(markets);

        // Act
        List<Market> result = marketService.listMarkets();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(TEST_MARKET_NAME, result.get(0).getName());
        verify(marketRepository).findAll();
    }

    @Test
    void listMarkets_NoMarkets_ReturnsEmptyList() {
        // Arrange
        when(marketRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<Market> result = marketService.listMarkets();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(marketRepository).findAll();
    }

    @Test
    void getMarketByName_ExistingName_ReturnsMarket() {
        // Arrange
        List<Market> markets = new ArrayList<>();
        markets.add(testMarket);
        when(marketRepository.findByName(TEST_MARKET_NAME)).thenReturn(markets);

        // Act
        Market result = marketService.getMarketByName(TEST_MARKET_NAME);

        // Assert
        assertNotNull(result);
        assertEquals(TEST_MARKET_NAME, result.getName());
        verify(marketRepository).findByName(TEST_MARKET_NAME);
    }

    @Test
    void getMarketByName_NonExistingName_ThrowsMarketException() {
        // Arrange
        String nonExistingName = "nonExistingMarket";
        when(marketRepository.findByName(nonExistingName)).thenReturn(Collections.emptyList());

        // Act & Assert
        NoSuchElementException exception = assertThrows(NoSuchElementException.class, () -> {
            marketService.getMarketByName(nonExistingName);
        });

        assertEquals("No market found with name: " + nonExistingName, exception.getMessage());
        verify(marketRepository).findByName(nonExistingName);
    }

    @Test
    void getMarketByName_NullName_ThrowsMarketException() {
        // Act & Assert
        MarketException exception = assertThrows(MarketException.class, () -> {
            marketService.getMarketByName(null);
        });

        assertEquals("Market name cannot be null", exception.getMessage());
        verify(marketRepository, never()).findByName(any());
    }
}