package com.anton.config;

//import com.anton.model.Pokemon;
//import com.anton.repository.PokemonRepository;
import com.anton.core.model.Market;
import com.anton.core.model.Pokemon;
import com.anton.core.repository.MarketRepository;
import com.anton.core.repository.PokemonRepository;
import com.anton.market.service.MarketEntryService;
import com.anton.market.service.MarketService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import static org.springframework.core.Ordered.HIGHEST_PRECEDENCE;

@Configuration
public class DataInitializer {

    @Bean
    @Order(HIGHEST_PRECEDENCE)
    public CommandLineRunner initDatabase(PokemonRepository pokemonRepository, MarketService marketService,
        MarketEntryService marketEntryService) {
        return args -> {
            // Initialize Pokemon if needed
            if (pokemonRepository.count() == 0) {
                System.out.println("Initializing database with sample Pokemon data...");

                // Add some sample Pokemon
                Pokemon pikachu = new Pokemon("Pikachu", "Electric", 25, 1000.0);
                Pokemon charizard = new Pokemon("Charizard", "Fire/Flying", 36, 1500.0);
                Pokemon bulbasaur = new Pokemon("Bulbasaur", "Grass/Poison", 5, 500.0);
                Pokemon squrtle = new Pokemon("Squirtle", "Water", 5, 500.0);
                Pokemon Mewtwo = new Pokemon("Mewtwo", "Psychic", 70, 5000.0);

                pokemonRepository.save(pikachu);
                pokemonRepository.save(charizard);
                pokemonRepository.save(bulbasaur);
                pokemonRepository.save(squrtle);
                pokemonRepository.save(Mewtwo);

                Market market = marketService.createMarket(new Market("Kanto_Market"));

                marketEntryService.populateMarket(market, pikachu.getId(), 100);
                marketEntryService.populateMarket(market, charizard.getId(), 50);
                marketEntryService.populateMarket(market, bulbasaur.getId(), 200);
                marketEntryService.populateMarket(market, squrtle.getId(), 200);
                marketEntryService.populateMarket(market, Mewtwo.getId(), 5);


                System.out.println("Sample Pokemon data initialized successfully!");




            } else {
                System.out.println("Database already contains data, skipping initialization.");
            }
        };
    }
}
