package com.anton.trading.exception;

public class InvalidPokemonParameterException extends RuntimeException {
    public InvalidPokemonParameterException(String message) {
        super(message);
    }
}