package com.anton.dto;

import com.anton.core.model.Pokemon;

public record PokemonStock(Pokemon pokemon, int quantity, double pricePerUnit){

    @Override
    public String toString()
    {
        return pokemon + " | Quantity: " + quantity + " | Price per unit: " + pricePerUnit;
    }
}

