package com.anton.market.service;

import com.anton.core.model.Market;
import com.anton.core.model.MarketEntry;
import com.anton.core.repository.MarketEntryRepository;
import com.anton.market.exception.MarketEntryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarketEntryServiceTest {

    @Mock
    private MarketEntryRepository marketEntryRepository;

    @InjectMocks
    private MarketEntryService marketEntryService;

    private Market testMarket;
    private MarketEntry testMarketEntry;
    private static final String TEST_MARKET_NAME = "testMarket";
    private static final long TEST_ITEM_ID = 1L;
    private static final int TEST_QUANTITY = 10;
    private static final double TEST_PRICE = 100.0;

    @BeforeEach
    void setUp() {
        testMarket = new Market(TEST_MARKET_NAME);
        testMarketEntry = new MarketEntry(testMarket, TEST_ITEM_ID, TEST_QUANTITY, TEST_PRICE);
    }

    @Test
    void populateMarket_ValidParameters_CreatesMarketEntry() {
        // Arrange
        when(marketEntryRepository.save(any(MarketEntry.class))).thenReturn(testMarketEntry);

        // Act
        marketEntryService.populateMarket(testMarket, TEST_ITEM_ID, TEST_QUANTITY, TEST_PRICE);

        // Assert
        verify(marketEntryRepository).save(any(MarketEntry.class));
    }

    @Test
    void populateMarket_NullMarket_ThrowsMarketEntryException() {
        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.populateMarket(null, TEST_ITEM_ID, TEST_QUANTITY, TEST_PRICE);
        });

        assertEquals("Market cannot be null", exception.getMessage());
        verify(marketEntryRepository, never()).save(any(MarketEntry.class));
    }

    @Test
    void populateMarket_NegativeItemId_ThrowsMarketEntryException() {
        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.populateMarket(testMarket, -1L, TEST_QUANTITY, TEST_PRICE);
        });

        assertEquals("Item ID cannot be negative", exception.getMessage());
        verify(marketEntryRepository, never()).save(any(MarketEntry.class));
    }

    @Test
    void populateMarket_ZeroItemsCount_ThrowsMarketEntryException() {
        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.populateMarket(testMarket, TEST_ITEM_ID, 0, TEST_PRICE);
        });

        assertEquals("Items count must be greater than zero", exception.getMessage());
        verify(marketEntryRepository, never()).save(any(MarketEntry.class));
    }

    @Test
    void populateMarket_NegativeItemsCount_ThrowsMarketEntryException() {
        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.populateMarket(testMarket, TEST_ITEM_ID, -1, TEST_PRICE);
        });

        assertEquals("Items count must be greater than zero", exception.getMessage());
        verify(marketEntryRepository, never()).save(any(MarketEntry.class));
    }

    @Test
    void populateMarket_ZeroPrice_ThrowsMarketEntryException() {
        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.populateMarket(testMarket, TEST_ITEM_ID, TEST_QUANTITY, 0);
        });

        assertEquals("Price must be greater than zero", exception.getMessage());
        verify(marketEntryRepository, never()).save(any(MarketEntry.class));
    }

    @Test
    void populateMarket_NegativePrice_ThrowsMarketEntryException() {
        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.populateMarket(testMarket, TEST_ITEM_ID, TEST_QUANTITY, -1.0);
        });

        assertEquals("Price must be greater than zero", exception.getMessage());
        verify(marketEntryRepository, never()).save(any(MarketEntry.class));
    }

    @Test
    void getMarketEntries_ValidMarket_ReturnsEntries() {
        // Arrange
        List<MarketEntry> entries = new ArrayList<>();
        entries.add(testMarketEntry);
        when(marketEntryRepository.findByMarket(testMarket)).thenReturn(entries);

        // Act
        Iterable<MarketEntry> result = marketEntryService.getMarketEntries(testMarket);

        // Assert
        assertNotNull(result);
        assertTrue(result.iterator().hasNext());
        assertEquals(testMarketEntry, result.iterator().next());
        verify(marketEntryRepository).findByMarket(testMarket);
    }

    @Test
    void getMarketEntries_NullMarket_ThrowsMarketEntryException() {
        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.getMarketEntries(null);
        });

        assertEquals("Market cannot be null", exception.getMessage());
        verify(marketEntryRepository, never()).findByMarket(any());
    }

    @Test
    void getMarketEntriesForPokemon_ValidParameters_ReturnsMarketEntry() {
        // Arrange
        List<MarketEntry> entries = new ArrayList<>();
        entries.add(testMarketEntry);
        when(marketEntryRepository.findByMarketAndId(testMarket, TEST_ITEM_ID)).thenReturn(entries);

        // Act
        MarketEntry result = marketEntryService.getMarketEntriesForPokemon(testMarket, TEST_ITEM_ID);

        // Assert
        assertNotNull(result);
        assertEquals(testMarketEntry, result);
        verify(marketEntryRepository).findByMarketAndId(testMarket, TEST_ITEM_ID);
    }

    @Test
    void getMarketEntriesForPokemon_NullMarket_ThrowsMarketEntryException() {
        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.getMarketEntriesForPokemon(null, TEST_ITEM_ID);
        });

        assertEquals("Market cannot be null", exception.getMessage());
        verify(marketEntryRepository, never()).findByMarketAndId(any(), any());
    }

    @Test
    void getMarketEntriesForPokemon_NullId_ThrowsMarketEntryException() {
        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.getMarketEntriesForPokemon(testMarket, null);
        });

        assertEquals("Pokemon id cannot be null", exception.getMessage());
        verify(marketEntryRepository, never()).findByMarketAndId(any(), any());
    }

    @Test
    void getMarketEntriesForPokemon_NoEntriesFound_ThrowsMarketEntryException() {
        // Arrange
        when(marketEntryRepository.findByMarketAndId(testMarket, TEST_ITEM_ID)).thenReturn(Collections.emptyList());

        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.getMarketEntriesForPokemon(testMarket, TEST_ITEM_ID);
        });

        assertEquals("No market entries found for market: " + testMarket.getName() + " and pokemon id: " + TEST_ITEM_ID, exception.getMessage());
        verify(marketEntryRepository).findByMarketAndId(testMarket, TEST_ITEM_ID);
    }

    @Test
    void sellMarketEntry_ValidParameters_UpdatesQuantity() {
        // Arrange
        int quantitySold = 5;
        int expectedRemainingQuantity = TEST_QUANTITY - quantitySold;

        // Act
        marketEntryService.sellMarketEntry(testMarketEntry, quantitySold);

        // Assert
        assertEquals(expectedRemainingQuantity, testMarketEntry.getQuantity());
        verify(marketEntryRepository).save(testMarketEntry);
    }

    @Test
    void sellMarketEntry_NullMarketEntry_ThrowsMarketEntryException() {
        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.sellMarketEntry(null, 5);
        });

        assertEquals("Market entry cannot be null", exception.getMessage());
        verify(marketEntryRepository, never()).save(any());
    }

    @Test
    void sellMarketEntry_ZeroQuantitySold_ThrowsMarketEntryException() {
        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.sellMarketEntry(testMarketEntry, 0);
        });

        assertEquals("Quantity sold must be greater than zero", exception.getMessage());
        verify(marketEntryRepository, never()).save(any());
    }

    @Test
    void sellMarketEntry_NegativeQuantitySold_ThrowsMarketEntryException() {
        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.sellMarketEntry(testMarketEntry, -1);
        });

        assertEquals("Quantity sold must be greater than zero", exception.getMessage());
        verify(marketEntryRepository, never()).save(any());
    }

    @Test
    void sellMarketEntry_QuantitySoldGreaterThanAvailable_ThrowsMarketEntryException() {
        // Arrange
        int quantitySold = TEST_QUANTITY + 1;

        // Act & Assert
        MarketEntryException exception = assertThrows(MarketEntryException.class, () -> {
            marketEntryService.sellMarketEntry(testMarketEntry, quantitySold);
        });

        assertEquals("Not enough stock available to sell. Available: " + TEST_QUANTITY + ", Requested: " + quantitySold, exception.getMessage());
        verify(marketEntryRepository, never()).save(any());
    }
}
