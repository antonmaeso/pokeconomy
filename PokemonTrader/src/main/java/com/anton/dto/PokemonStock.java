package com.anton.dto;

import com.anton.core.model.Pokemon;

public record PokemonStock(Pokemon pokemon, int quantity) {

    @Override
    public String toString()
    {
        return pokemon + " | Quantity: " + quantity;
    }
}

