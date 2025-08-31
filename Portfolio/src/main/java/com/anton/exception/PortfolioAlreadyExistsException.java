package com.anton.exception;

public class PortfolioAlreadyExistsException extends RuntimeException
{
    public PortfolioAlreadyExistsException(String message)
    {
        super(message);
    }
}
