package com.anton.trading.service;

import com.anton.core.model.Pokemon;
import com.anton.core.repository.PokemonRepository;
import com.anton.trading.exception.InvalidPokemonParameterException;
import com.anton.trading.exception.PokemonNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PokemonServiceTest {

    @Mock
    private PokemonRepository pokemonRepository;

    @InjectMocks
    private PokemonService pokemonService;

    private Pokemon testPokemon;
    private static final long TEST_POKEMON_ID = 1L;
    private static final String TEST_POKEMON_NAME = "Pikachu";

    @BeforeEach
    void setUp() {
        testPokemon = new Pokemon();
        testPokemon.setId(TEST_POKEMON_ID);
        testPokemon.setName(TEST_POKEMON_NAME);
    }

    // Tests for getPokemon method

    @Test
    void getPokemon_ValidId_ReturnsPokemon() {
        // Arrange
        when(pokemonRepository.findById(TEST_POKEMON_ID)).thenReturn(Optional.of(testPokemon));

        // Act
        Pokemon result = pokemonService.getPokemon(TEST_POKEMON_ID);

        // Assert
        assertNotNull(result);
        assertEquals(TEST_POKEMON_ID, result.getId());
        assertEquals(TEST_POKEMON_NAME, result.getName());
        verify(pokemonRepository).findById(TEST_POKEMON_ID);
    }

    @Test
    void getPokemon_NegativeId_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonService.getPokemon(-1L);
        });

        assertEquals("Pokemon ID cannot be negative: -1", exception.getMessage());
        verify(pokemonRepository, never()).findById(anyLong());
    }

    @Test
    void getPokemon_NonExistingId_ThrowsPokemonNotFoundException() {
        // Arrange
        when(pokemonRepository.findById(TEST_POKEMON_ID)).thenReturn(Optional.empty());

        // Act & Assert
        PokemonNotFoundException exception = assertThrows(PokemonNotFoundException.class, () -> {
            pokemonService.getPokemon(TEST_POKEMON_ID);
        });

        assertEquals("Pokemon not found with ID: " + TEST_POKEMON_ID, exception.getMessage());
        verify(pokemonRepository).findById(TEST_POKEMON_ID);
    }

    // Tests for getPokemonByName method

    @Test
    void getPokemonByName_ValidName_ReturnsPokemon() {
        // Arrange
        List<Pokemon> pokemonList = new ArrayList<>();
        pokemonList.add(testPokemon);
        when(pokemonRepository.findAll()).thenReturn(pokemonList);

        // Act
        Pokemon result = pokemonService.getPokemonByName(TEST_POKEMON_NAME);

        // Assert
        assertNotNull(result);
        assertEquals(TEST_POKEMON_ID, result.getId());
        assertEquals(TEST_POKEMON_NAME, result.getName());
        verify(pokemonRepository).findAll();
    }

    @Test
    void getPokemonByName_CaseInsensitiveName_ReturnsPokemon() {
        // Arrange
        List<Pokemon> pokemonList = new ArrayList<>();
        pokemonList.add(testPokemon);
        when(pokemonRepository.findAll()).thenReturn(pokemonList);

        // Act
        Pokemon result = pokemonService.getPokemonByName("pikachu"); // lowercase

        // Assert
        assertNotNull(result);
        assertEquals(TEST_POKEMON_ID, result.getId());
        assertEquals(TEST_POKEMON_NAME, result.getName());
        verify(pokemonRepository).findAll();
    }

    @Test
    void getPokemonByName_NullName_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonService.getPokemonByName(null);
        });

        assertEquals("Pokemon name cannot be null", exception.getMessage());
        verify(pokemonRepository, never()).findAll();
    }

    @Test
    void getPokemonByName_EmptyName_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonService.getPokemonByName("");
        });

        assertEquals("Pokemon name cannot be empty", exception.getMessage());
        verify(pokemonRepository, never()).findAll();
    }

    @Test
    void getPokemonByName_WhitespaceName_ThrowsInvalidPokemonParameterException() {
        // Act & Assert
        InvalidPokemonParameterException exception = assertThrows(InvalidPokemonParameterException.class, () -> {
            pokemonService.getPokemonByName("   ");
        });

        assertEquals("Pokemon name cannot be empty", exception.getMessage());
        verify(pokemonRepository, never()).findAll();
    }

    @Test
    void getPokemonByName_NonExistingName_ThrowsPokemonNotFoundException() {
        // Arrange
        List<Pokemon> pokemonList = new ArrayList<>();
        pokemonList.add(testPokemon);
        when(pokemonRepository.findAll()).thenReturn(pokemonList);

        // Act & Assert
        PokemonNotFoundException exception = assertThrows(PokemonNotFoundException.class, () -> {
            pokemonService.getPokemonByName("Charizard");
        });

        assertEquals("Pokemon not found with name: Charizard", exception.getMessage());
        verify(pokemonRepository).findAll();
    }

    @Test
    void getPokemonByName_EmptyRepository_ThrowsPokemonNotFoundException() {
        // Arrange
        when(pokemonRepository.findAll()).thenReturn(Collections.emptyList());

        // Act & Assert
        PokemonNotFoundException exception = assertThrows(PokemonNotFoundException.class, () -> {
            pokemonService.getPokemonByName(TEST_POKEMON_NAME);
        });

        assertEquals("No Pokemon found in the repository", exception.getMessage());
        verify(pokemonRepository).findAll();
    }

    @Test
    void getPokemonByName_NullRepository_ThrowsPokemonNotFoundException() {
        // Arrange
        when(pokemonRepository.findAll()).thenReturn(null);

        // Act & Assert
        PokemonNotFoundException exception = assertThrows(PokemonNotFoundException.class, () -> {
            pokemonService.getPokemonByName(TEST_POKEMON_NAME);
        });

        assertEquals("No Pokemon found in the repository", exception.getMessage());
        verify(pokemonRepository).findAll();
    }

    @Test
    void getPokemonByName_PokemonWithNullName_HandlesGracefully() {
        // Arrange
        Pokemon nullNamePokemon = new Pokemon();
        nullNamePokemon.setId(2L);
        nullNamePokemon.setName(null);
        
        List<Pokemon> pokemonList = new ArrayList<>();
        pokemonList.add(nullNamePokemon);
        pokemonList.add(testPokemon);
        when(pokemonRepository.findAll()).thenReturn(pokemonList);

        // Act
        Pokemon result = pokemonService.getPokemonByName(TEST_POKEMON_NAME);

        // Assert
        assertNotNull(result);
        assertEquals(TEST_POKEMON_ID, result.getId());
        assertEquals(TEST_POKEMON_NAME, result.getName());
        verify(pokemonRepository).findAll();
    }
}