package com.anton;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
@Configuration
@ComponentScan(basePackages = "com.anton.market")
@EntityScan(basePackages = "com.anton.core.model")
public class PokemonTrader {
}