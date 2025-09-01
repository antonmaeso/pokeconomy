package com.anton.trading.service;

import com.anton.core.model.Market;
import com.anton.core.model.MarketEntry;
import com.anton.core.model.Pokemon;
import com.anton.core.model.Portfolio;
import com.anton.core.model.PortfolioEntry;
import com.anton.core.repository.MarketRepository;
import com.anton.dto.PokemonStock;
import com.anton.market.service.MarketEntryService;
import com.anton.market.service.MarketService;
import com.anton.portfolio.service.PortfolioEntryServiceInterface;
import com.anton.portfolio.service.PortfolioServiceInterface;
import com.anton.trading.exception.InvalidPokemonParameterException;
import com.anton.trading.exception.PokemonNotFoundException;
import com.anton.trading.exception.PokemonTradingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PokemonTradingServiceTest {

    @Mock
    private PokemonService pokemonService;

    @Mock
    private MarketRepository marketRepository;

    @Mock
    private MarketService marketService;

    @Mock
    private MarketEntryService marketEntryService;

    @Mock
    private PortfolioServiceInterface portfolioService;

    @Mock
    private PortfolioEntryServiceInterface portfolioEntryService;

    @InjectMocks
    private PokemonTradingService pokemonTradingService;

    @Captor
    private ArgumentCaptor<Double> doubleCaptor;

    private Pokemon testPokemon;
    private Market testMarket;
    private MarketEntry testMarketEntry;
    private Portfolio testPortfolio;
    private PortfolioEntry testPortfolioEntry;
    private List<PortfolioEntry> testPortfolioEntries;
    private List<MarketEntry> testMarketEntries;

    private static final long TEST_POKEMON_ID = 1L;
    private static final String TEST_POKEMON_NAME = "Pikachu";
    private static final String TEST_MARKET_NAME = "PokeMart";
    private static final int TEST_QUANTITY = 5;

    @BeforeEach
    void setUp() {
        // Set up Pokemon
        testPokemon = new Pokemon();
        testPokemon.setId(TEST_POKEMON_ID);
        testPokemon.setName(TEST_POKEMON_NAME);

        // Set up Market
        testMarket = new Market(TEST_MARKET_NAME);

        // Set up MarketEntry
        testMarketEntry = new MarketEntry(testMarket, TEST_POKEMON_ID, TEST_QUANTITY, 100.00);

        // Set up Portfolio
        testPortfolio = new Portfolio();
        testPortfolio.setId(1L);
        testPortfolio.setBalance(1000.0); // Set a default balance

        // Set up PortfolioEntry
        testPortfolioEntry = new PortfolioEntry();
        testPortfolioEntry.setItemKey(TEST_POKEMON_ID);
        testPortfolioEntry.setQuantity(TEST_QUANTITY);

        // Set up collections
        testPortfolioEntries = new ArrayList<>();
        testPortfolioEntries.add(testPortfolioEntry);

        testMarketEntries = new ArrayList<>();
        testMarketEntries.add(testMarketEntry);
    }

    // Tests for buyItemFromMarket method

    @Test
    void buyItemFromMarket_ValidParameters_ReturnsPokemonStock() {
        // Arrange
        when(marketService.getMarketByName(TEST_MARKET_NAME)).thenReturn(testMarket);
        when(pokemonService.getPokemonByName(TEST_POKEMON_NAME)).thenReturn(testPokemon);
        when(marketEntryService.getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID)).thenReturn(testMarketEntry);
        when(portfolioService.getCurrentUserPortfolio()).thenReturn(testPortfolio);
        doNothing().when(marketEntryService).sellMarketEntry(testMarketEntry, TEST_QUANTITY);
        doNothing().when(portfolioEntryService).addToPortfolio(testPortfolio, TEST_POKEMON_ID, TEST_QUANTITY);
        when(portfolioService.updateBalance(eq(testPortfolio), anyDouble())).thenReturn(testPortfolio);

        // Act
        PokemonStock result = pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, TEST_POKEMON_NAME, TEST_QUANTITY);

        // Assert
        assertNotNull(result);
        assertEquals(testPokemon, result.pokemon());
        assertEquals(TEST_QUANTITY, result.quantity());
        verify(marketService).getMarketByName(TEST_MARKET_NAME);
        verify(pokemonService).getPokemonByName(TEST_POKEMON_NAME);
        verify(marketEntryService).getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID);
        verify(portfolioService).getCurrentUserPortfolio();
        verify(marketEntryService).sellMarketEntry(testMarketEntry, TEST_QUANTITY);
        verify(portfolioEntryService).addToPortfolio(testPortfolio, TEST_POKEMON_ID, TEST_QUANTITY);

        // Verify that updateBalance was called with the correct parameters
        double expectedNewBalance = testPortfolio.getBalance() - (testMarketEntry.getPrice() * TEST_QUANTITY);
        verify(portfolioService).updateBalance(testPortfolio, expectedNewBalance);
    }

    @Test
    void buyItemFromMarket_NullMarketName_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonTradingService.buyItemFromMarket(null, TEST_POKEMON_NAME, TEST_QUANTITY);
        });

        assertEquals("Market name cannot be null or empty", exception.getMessage());
        verify(marketService, never()).getMarketByName(any());
    }

    @Test
    void buyItemFromMarket_EmptyMarketName_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonTradingService.buyItemFromMarket("", TEST_POKEMON_NAME, TEST_QUANTITY);
        });

        assertEquals("Market name cannot be null or empty", exception.getMessage());
        verify(marketService, never()).getMarketByName(any());
    }

    @Test
    void buyItemFromMarket_NullItemName_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, null, TEST_QUANTITY);
        });

        assertEquals("Item name cannot be null or empty", exception.getMessage());
        verify(marketService, never()).getMarketByName(any());
    }

    @Test
    void buyItemFromMarket_EmptyItemName_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, "", TEST_QUANTITY);
        });

        assertEquals("Item name cannot be null or empty", exception.getMessage());
        verify(marketService, never()).getMarketByName(any());
    }

    @Test
    void buyItemFromMarket_ZeroQuantity_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, TEST_POKEMON_NAME, 0);
        });

        assertEquals("Quantity must be greater than zero: 0", exception.getMessage());
        verify(marketService, never()).getMarketByName(any());
    }

    @Test
    void buyItemFromMarket_NegativeQuantity_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, TEST_POKEMON_NAME, -1);
        });

        assertEquals("Quantity must be greater than zero: -1", exception.getMessage());
        verify(marketService, never()).getMarketByName(any());
    }

    @Test
    void buyItemFromMarket_NullMarket_ThrowsPokemonTradingException() {
        // Arrange
        when(marketService.getMarketByName(TEST_MARKET_NAME)).thenReturn(null);

        // Act & Assert
        PokemonTradingException exception = assertThrows(PokemonTradingException.class, () -> {
            pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, TEST_POKEMON_NAME, TEST_QUANTITY);
        });

        assertEquals("Market not found: " + TEST_MARKET_NAME, exception.getMessage());
        verify(marketService).getMarketByName(TEST_MARKET_NAME);
        verify(pokemonService, never()).getPokemonByName(any());
    }

    @Test
    void buyItemFromMarket_PokemonNotFound_ThrowsPokemonNotFoundException() {
        // Arrange
        when(marketService.getMarketByName(TEST_MARKET_NAME)).thenReturn(testMarket);
        when(pokemonService.getPokemonByName(TEST_POKEMON_NAME)).thenThrow(new PokemonNotFoundException("Pokemon not found with name: " + TEST_POKEMON_NAME));

        // Act & Assert
        PokemonNotFoundException exception = assertThrows(PokemonNotFoundException.class, () -> {
            pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, TEST_POKEMON_NAME, TEST_QUANTITY);
        });

        assertEquals("Pokemon not found with name: " + TEST_POKEMON_NAME, exception.getMessage());
        verify(marketService).getMarketByName(TEST_MARKET_NAME);
        verify(pokemonService).getPokemonByName(TEST_POKEMON_NAME);
        verify(marketEntryService, never()).getMarketEntriesForPokemon(any(), anyLong());
    }

    @Test
    void buyItemFromMarket_NullMarketEntries_ThrowsPokemonTradingException() {
        // Arrange
        when(marketService.getMarketByName(TEST_MARKET_NAME)).thenReturn(testMarket);
        when(pokemonService.getPokemonByName(TEST_POKEMON_NAME)).thenReturn(testPokemon);
        when(marketEntryService.getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID)).thenReturn(null);

        // Act & Assert
        PokemonTradingException exception = assertThrows(PokemonTradingException.class, () -> {
            pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, TEST_POKEMON_NAME, TEST_QUANTITY);
        });

        assertEquals("No market entries found for Pokémon: " + TEST_POKEMON_NAME, exception.getMessage());
        verify(marketService).getMarketByName(TEST_MARKET_NAME);
        verify(pokemonService).getPokemonByName(TEST_POKEMON_NAME);
        verify(marketEntryService).getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID);
        verify(marketEntryService, never()).sellMarketEntry(any(), anyInt());
    }

    @Test
    void buyItemFromMarket_NullPortfolio_ThrowsPokemonTradingException() {
        // Arrange
        when(marketService.getMarketByName(TEST_MARKET_NAME)).thenReturn(testMarket);
        when(pokemonService.getPokemonByName(TEST_POKEMON_NAME)).thenReturn(testPokemon);
        when(marketEntryService.getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID)).thenReturn(testMarketEntry);
        doNothing().when(marketEntryService).sellMarketEntry(testMarketEntry, TEST_QUANTITY);
        when(portfolioService.getCurrentUserPortfolio()).thenReturn(null);

        // Act & Assert
        PokemonTradingException exception = assertThrows(PokemonTradingException.class, () -> {
            pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, TEST_POKEMON_NAME, TEST_QUANTITY);
        });

        assertEquals("Current user portfolio not found", exception.getMessage());
        verify(marketService).getMarketByName(TEST_MARKET_NAME);
        verify(pokemonService).getPokemonByName(TEST_POKEMON_NAME);
        verify(marketEntryService).getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID);
        verify(marketEntryService).sellMarketEntry(testMarketEntry, TEST_QUANTITY);
        verify(portfolioService).getCurrentUserPortfolio();
        verify(portfolioEntryService, never()).addToPortfolio(any(), anyLong(), anyInt());
    }

    @Test
    void buyItemFromMarket_InsufficientBalance_ThrowsPokemonTradingException() {
        // Arrange
        // Set a very low balance that won't be enough for the purchase
        testPortfolio.setBalance(10.0);

        when(marketService.getMarketByName(TEST_MARKET_NAME)).thenReturn(testMarket);
        when(pokemonService.getPokemonByName(TEST_POKEMON_NAME)).thenReturn(testPokemon);
        when(marketEntryService.getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID)).thenReturn(testMarketEntry);
        when(portfolioService.getCurrentUserPortfolio()).thenReturn(testPortfolio);
        doNothing().when(marketEntryService).sellMarketEntry(testMarketEntry, TEST_QUANTITY);

        // Act & Assert
        PokemonTradingException exception = assertThrows(PokemonTradingException.class, () -> {
            pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, TEST_POKEMON_NAME, TEST_QUANTITY);
        });

        // Calculate the expected balance after purchase
        double expectedBalance = testPortfolio.getBalance() - (testMarketEntry.getPrice() * TEST_QUANTITY);

        assertEquals("Insufficient balance to buy items. Current balance: " + expectedBalance, exception.getMessage());
        verify(marketService).getMarketByName(TEST_MARKET_NAME);
        verify(pokemonService).getPokemonByName(TEST_POKEMON_NAME);
        verify(marketEntryService).getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID);
        verify(portfolioService).getCurrentUserPortfolio();
        verify(marketEntryService).sellMarketEntry(testMarketEntry, TEST_QUANTITY);
        verify(portfolioEntryService, never()).addToPortfolio(any(), anyLong(), anyInt());
        verify(portfolioService, never()).updateBalance(any(), anyDouble());
    }

    @Test
    void buyItemFromMarket_BalanceExactlyEqualToCost_Success() {
        // Arrange
        // Set balance exactly equal to the cost of the purchase
        double cost = testMarketEntry.getPrice() * TEST_QUANTITY;
        testPortfolio.setBalance(cost);

        when(marketService.getMarketByName(TEST_MARKET_NAME)).thenReturn(testMarket);
        when(pokemonService.getPokemonByName(TEST_POKEMON_NAME)).thenReturn(testPokemon);
        when(marketEntryService.getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID)).thenReturn(testMarketEntry);
        when(portfolioService.getCurrentUserPortfolio()).thenReturn(testPortfolio);
        doNothing().when(marketEntryService).sellMarketEntry(testMarketEntry, TEST_QUANTITY);
        doNothing().when(portfolioEntryService).addToPortfolio(testPortfolio, TEST_POKEMON_ID, TEST_QUANTITY);
        when(portfolioService.updateBalance(eq(testPortfolio), anyDouble())).thenReturn(testPortfolio);

        // Act
        PokemonStock result = pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, TEST_POKEMON_NAME, TEST_QUANTITY);

        // Assert
        assertNotNull(result);
        assertEquals(testPokemon, result.pokemon());
        assertEquals(TEST_QUANTITY, result.quantity());

        // Verify that updateBalance was called with the correct parameters
        double expectedNewBalance = 0.0; // Balance should be 0 after purchase
        verify(portfolioService).updateBalance(testPortfolio, expectedNewBalance);
    }

    @Test
    void buyItemFromMarket_BalanceSlightlyMoreThanCost_Success() {
        // Arrange
        // Set balance slightly more than the cost of the purchase
        double cost = testMarketEntry.getPrice() * TEST_QUANTITY;
        double smallExtraAmount = 0.01;
        testPortfolio.setBalance(cost + smallExtraAmount);

        when(marketService.getMarketByName(TEST_MARKET_NAME)).thenReturn(testMarket);
        when(pokemonService.getPokemonByName(TEST_POKEMON_NAME)).thenReturn(testPokemon);
        when(marketEntryService.getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID)).thenReturn(testMarketEntry);
        when(portfolioService.getCurrentUserPortfolio()).thenReturn(testPortfolio);
        doNothing().when(marketEntryService).sellMarketEntry(testMarketEntry, TEST_QUANTITY);
        doNothing().when(portfolioEntryService).addToPortfolio(testPortfolio, TEST_POKEMON_ID, TEST_QUANTITY);
        when(portfolioService.updateBalance(eq(testPortfolio), anyDouble())).thenReturn(testPortfolio);

        // Act
        PokemonStock result = pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, TEST_POKEMON_NAME, TEST_QUANTITY);

        // Assert
        assertNotNull(result);
        assertEquals(testPokemon, result.pokemon());
        assertEquals(TEST_QUANTITY, result.quantity());

        // Verify that updateBalance was called with the correct parameters
        verify(portfolioService).updateBalance(eq(testPortfolio), doubleCaptor.capture());

        // Check that the captured value is close to the expected value
        double capturedValue = doubleCaptor.getValue();
        assertTrue(Math.abs(capturedValue - smallExtraAmount) < 0.0001,
                "Expected balance close to " + smallExtraAmount + " but was " + capturedValue);
    }

    @Test
    void buyItemFromMarket_BalanceSlightlyLessThanCost_ThrowsPokemonTradingException() {
        // Arrange
        // Set balance slightly less than the cost of the purchase
        double cost = testMarketEntry.getPrice() * TEST_QUANTITY;
        double smallShortage = 0.01;
        testPortfolio.setBalance(cost - smallShortage);

        when(marketService.getMarketByName(TEST_MARKET_NAME)).thenReturn(testMarket);
        when(pokemonService.getPokemonByName(TEST_POKEMON_NAME)).thenReturn(testPokemon);
        when(marketEntryService.getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID)).thenReturn(testMarketEntry);
        when(portfolioService.getCurrentUserPortfolio()).thenReturn(testPortfolio);
        doNothing().when(marketEntryService).sellMarketEntry(testMarketEntry, TEST_QUANTITY);

        // Act & Assert
        PokemonTradingException exception = assertThrows(PokemonTradingException.class, () -> {
            pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, TEST_POKEMON_NAME, TEST_QUANTITY);
        });

        // Calculate the expected balance after purchase
        double expectedBalance = testPortfolio.getBalance() - cost;

        assertEquals("Insufficient balance to buy items. Current balance: " + expectedBalance, exception.getMessage());
        verify(marketService).getMarketByName(TEST_MARKET_NAME);
        verify(pokemonService).getPokemonByName(TEST_POKEMON_NAME);
        verify(marketEntryService).getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID);
        verify(portfolioService).getCurrentUserPortfolio();
        verify(marketEntryService).sellMarketEntry(testMarketEntry, TEST_QUANTITY);
        verify(portfolioEntryService, never()).addToPortfolio(any(), anyLong(), anyInt());
        verify(portfolioService, never()).updateBalance(any(), anyDouble());
    }

    @Test
    void buyItemFromMarket_ZeroBalance_ThrowsPokemonTradingException() {
        // Arrange
        // Set balance to zero
        testPortfolio.setBalance(0.0);

        when(marketService.getMarketByName(TEST_MARKET_NAME)).thenReturn(testMarket);
        when(pokemonService.getPokemonByName(TEST_POKEMON_NAME)).thenReturn(testPokemon);
        when(marketEntryService.getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID)).thenReturn(testMarketEntry);
        when(portfolioService.getCurrentUserPortfolio()).thenReturn(testPortfolio);
        doNothing().when(marketEntryService).sellMarketEntry(testMarketEntry, TEST_QUANTITY);

        // Act & Assert
        PokemonTradingException exception = assertThrows(PokemonTradingException.class, () -> {
            pokemonTradingService.buyItemFromMarket(TEST_MARKET_NAME, TEST_POKEMON_NAME, TEST_QUANTITY);
        });

        // Calculate the expected balance after purchase
        double expectedBalance = testPortfolio.getBalance() - (testMarketEntry.getPrice() * TEST_QUANTITY);

        assertEquals("Insufficient balance to buy items. Current balance: " + expectedBalance, exception.getMessage());
        verify(marketService).getMarketByName(TEST_MARKET_NAME);
        verify(pokemonService).getPokemonByName(TEST_POKEMON_NAME);
        verify(marketEntryService).getMarketEntriesForPokemon(testMarket, TEST_POKEMON_ID);
        verify(portfolioService).getCurrentUserPortfolio();
        verify(marketEntryService).sellMarketEntry(testMarketEntry, TEST_QUANTITY);
        verify(portfolioEntryService, never()).addToPortfolio(any(), anyLong(), anyInt());
        verify(portfolioService, never()).updateBalance(any(), anyDouble());
    }

    // Tests for portfolioStocks method

    @Test
    void portfolioStocks_ValidEntries_ReturnsPokemonStocks() {
        // Arrange
        when(pokemonService.getPokemon(TEST_POKEMON_ID)).thenReturn(testPokemon);

        // Act
        List<PokemonStock> result = pokemonTradingService.portfolioStocks(testPortfolioEntries);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testPokemon, result.get(0).pokemon());
        assertEquals(TEST_QUANTITY, result.get(0).quantity());
        verify(pokemonService).getPokemon(TEST_POKEMON_ID);
    }

    @Test
    void portfolioStocks_NullEntries_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonTradingService.portfolioStocks(null);
        });

        assertEquals("Portfolio entries cannot be null", exception.getMessage());
        verify(pokemonService, never()).getPokemon(anyLong());
    }

    @Test
    void portfolioStocks_EmptyEntries_ReturnsEmptyList() {
        // Act
        List<PokemonStock> result = pokemonTradingService.portfolioStocks(Collections.emptyList());

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(pokemonService, never()).getPokemon(anyLong());
    }

    @Test
    void portfolioStocks_NullEntry_HandlesGracefully() {
        // Arrange
        List<PortfolioEntry> entriesWithNull = new ArrayList<>();
        entriesWithNull.add(null);
        entriesWithNull.add(testPortfolioEntry);
        when(pokemonService.getPokemon(TEST_POKEMON_ID)).thenReturn(testPokemon);

        // Act
        List<PokemonStock> result = pokemonTradingService.portfolioStocks(entriesWithNull);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testPokemon, result.get(0).pokemon());
        assertEquals(TEST_QUANTITY, result.get(0).quantity());
        verify(pokemonService).getPokemon(TEST_POKEMON_ID);
    }

    @Test
    void portfolioStocks_PokemonNotFound_ThrowsPokemonTradingException() {
        // Arrange
        when(pokemonService.getPokemon(TEST_POKEMON_ID)).thenThrow(new PokemonNotFoundException("Pokemon not found with ID: " + TEST_POKEMON_ID));

        // Act & Assert
        PokemonTradingException exception = assertThrows(PokemonTradingException.class, () -> {
            pokemonTradingService.portfolioStocks(testPortfolioEntries);
        });

        assertEquals("Unknown Pokémon for itemKey: " + TEST_POKEMON_ID, exception.getMessage());
        verify(pokemonService).getPokemon(TEST_POKEMON_ID);
    }

    // Tests for availableStocksForMarket method

    @Test
    void availableStocksForMarket_ValidName_ReturnsPokemonStocks() {
        // Arrange
        List<Market> markets = new ArrayList<>();
        markets.add(testMarket);
        when(marketRepository.findByName(TEST_MARKET_NAME)).thenReturn(markets);
        when(marketEntryService.getMarketEntries(testMarket)).thenReturn(testMarketEntries);
        when(pokemonService.getPokemon(TEST_POKEMON_ID)).thenReturn(testPokemon);

        // Act
        List<PokemonStock> result = pokemonTradingService.availableStocksForMarket(TEST_MARKET_NAME);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testPokemon, result.get(0).pokemon());
        assertEquals(TEST_QUANTITY, result.get(0).quantity());
        verify(marketRepository).findByName(TEST_MARKET_NAME);
        verify(marketEntryService).getMarketEntries(testMarket);
        verify(pokemonService).getPokemon(TEST_POKEMON_ID);
    }

    @Test
    void availableStocksForMarket_NullName_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonTradingService.availableStocksForMarket(null);
        });

        assertEquals("Market name cannot be null or empty", exception.getMessage());
        verify(marketRepository, never()).findByName(any());
    }

    @Test
    void availableStocksForMarket_EmptyName_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonTradingService.availableStocksForMarket("");
        });

        assertEquals("Market name cannot be null or empty", exception.getMessage());
        verify(marketRepository, never()).findByName(any());
    }

    @Test
    void availableStocksForMarket_MarketNotFound_ThrowsPokemonTradingException() {
        // Arrange
        when(marketRepository.findByName(TEST_MARKET_NAME)).thenReturn(null);

        // Act & Assert
        NoSuchElementException exception = assertThrows(NoSuchElementException.class, () -> {
            pokemonTradingService.availableStocksForMarket(TEST_MARKET_NAME);
        });

        assertEquals("No market found with name: " + TEST_MARKET_NAME, exception.getMessage());
        verify(marketRepository).findByName(TEST_MARKET_NAME);
    }

    @Test
    void availableStocksForMarket_EmptyMarketList_ThrowsPokemonTradingException() {
        // Arrange
        when(marketRepository.findByName(TEST_MARKET_NAME)).thenReturn(Collections.emptyList());

        // Act & Assert
        NoSuchElementException exception = assertThrows(NoSuchElementException.class, () -> {
            pokemonTradingService.availableStocksForMarket(TEST_MARKET_NAME);
        });

        assertEquals("No market found with name: " + TEST_MARKET_NAME, exception.getMessage());
        verify(marketRepository).findByName(TEST_MARKET_NAME);
    }

    @Test
    void availableStocksForMarket_EmptyMarketEntries_ReturnsEmptyList() {
        // Arrange
        List<Market> markets = new ArrayList<>();
        markets.add(testMarket);
        when(marketRepository.findByName(TEST_MARKET_NAME)).thenReturn(markets);
        when(marketEntryService.getMarketEntries(testMarket)).thenReturn(Collections.emptyList());

        // Act
        List<PokemonStock> result = pokemonTradingService.availableStocksForMarket(TEST_MARKET_NAME);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(marketRepository).findByName(TEST_MARKET_NAME);
        verify(marketEntryService).getMarketEntries(testMarket);
        verify(pokemonService, never()).getPokemon(anyLong());
    }

    @Test
    void availableStocksForMarket_NullMarketEntry_HandlesGracefully() {
        // Arrange
        List<Market> markets = new ArrayList<>();
        markets.add(testMarket);
        List<MarketEntry> entriesWithNull = new ArrayList<>();
        entriesWithNull.add(null);
        entriesWithNull.add(testMarketEntry);
        when(marketRepository.findByName(TEST_MARKET_NAME)).thenReturn(markets);
        when(marketEntryService.getMarketEntries(testMarket)).thenReturn(entriesWithNull);
        when(pokemonService.getPokemon(TEST_POKEMON_ID)).thenReturn(testPokemon);

        // Act
        List<PokemonStock> result = pokemonTradingService.availableStocksForMarket(TEST_MARKET_NAME);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testPokemon, result.get(0).pokemon());
        assertEquals(TEST_QUANTITY, result.get(0).quantity());
        verify(marketRepository).findByName(TEST_MARKET_NAME);
        verify(marketEntryService).getMarketEntries(testMarket);
        verify(pokemonService).getPokemon(TEST_POKEMON_ID);
    }

    @Test
    void availableStocksForMarket_PokemonNotFound_ThrowsPokemonTradingException() {
        // Arrange
        List<Market> markets = new ArrayList<>();
        markets.add(testMarket);
        when(marketRepository.findByName(TEST_MARKET_NAME)).thenReturn(markets);
        when(marketEntryService.getMarketEntries(testMarket)).thenReturn(testMarketEntries);
        when(pokemonService.getPokemon(TEST_POKEMON_ID)).thenThrow(new PokemonNotFoundException("Pokemon not found with ID: " + TEST_POKEMON_ID));

        // Act & Assert
        PokemonTradingException exception = assertThrows(PokemonTradingException.class, () -> {
            pokemonTradingService.availableStocksForMarket(TEST_MARKET_NAME);
        });

        assertEquals("Unknown Pokémon for itemKey: " + TEST_POKEMON_ID, exception.getMessage());
        verify(marketRepository).findByName(TEST_MARKET_NAME);
        verify(marketEntryService).getMarketEntries(testMarket);
        verify(pokemonService).getPokemon(TEST_POKEMON_ID);
    }
}
