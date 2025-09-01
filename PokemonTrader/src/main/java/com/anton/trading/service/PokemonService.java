package com.anton.trading.service;

import com.anton.core.model.Pokemon;
import com.anton.core.repository.PokemonRepository;
import com.anton.trading.exception.InvalidPokemonParameterException;
import com.anton.trading.exception.PokemonNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PokemonService
{
    private final PokemonRepository pokemonRepository;

    /**
     * Retrieves a Pokemon by its ID.
     *
     * @param id the ID of the Pokemon to retrieve
     * @return the Pokemon with the specified ID
     * @throws InvalidPokemonParameterException if the ID is negative
     * @throws PokemonNotFoundException if no Pokemon is found with the specified ID
     */
    public Pokemon getPokemon(long id)
    {
        if (id < 0) {
            throw new InvalidPokemonParameterException("Pokemon ID cannot be negative: " + id);
        }

        return pokemonRepository.findById(id)
            .orElseThrow(() -> new PokemonNotFoundException("Pokemon not found with ID: " + id));
    }

    /**
     * Retrieves a Pokemon by its name (case-insensitive).
     *
     * @param name the name of the Pokemon to retrieve
     * @return the Pokemon with the specified name
     * @throws InvalidPokemonParameterException if the name is null or empty
     * @throws PokemonNotFoundException if no Pokemon is found with the specified name
     */
    public Pokemon getPokemonByName(String name)
    {
        if (name == null) {
            throw new InvalidPokemonParameterException("Pokemon name cannot be null");
        }

        if (name.trim().isEmpty()) {
            throw new InvalidPokemonParameterException("Pokemon name cannot be empty");
        }

        List<Pokemon> allPokemon = pokemonRepository.findAll();
        if (allPokemon == null || allPokemon.isEmpty()) {
            throw new PokemonNotFoundException("No Pokemon found in the repository");
        }

        return allPokemon.stream()
            .filter(Objects::nonNull)
            .filter(p -> p.getName() != null && p.getName().equalsIgnoreCase(name))
            .findFirst()
            .orElseThrow(() -> new PokemonNotFoundException("Pokemon not found with name: " + name));
    }
}
