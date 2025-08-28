package com.anton.trading.service;

import com.anton.core.model.Pokemon;
import com.anton.core.repository.PokemonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PokemonService
{

    private final PokemonRepository pokemonRepository;

    public Pokemon getPokemon(long id)
    {
        return pokemonRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Pokemon not found: " + id));
    }

    public Pokemon getPokemonByName(String name)
    {
        return pokemonRepository.findAll().stream()
            .filter(p -> p.getName().equalsIgnoreCase(name))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Pokemon not found: " + name));
    }
}
