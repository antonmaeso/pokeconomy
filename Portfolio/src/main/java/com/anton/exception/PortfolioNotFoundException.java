package com.anton.exception;

public class PortfolioNotFoundException extends RuntimeException
{
    public PortfolioNotFoundException(String message)
    {
        super(message);
    }
}
