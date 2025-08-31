package com.anton;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.shell.command.annotation.CommandScan;

@SpringBootApplication(scanBasePackages = {"com.anton", "com.anton.market", "com.anton.trading"})
@EnableJpaRepositories(basePackages = "com.anton.core.repository")
@EntityScan(basePackages = "com.anton.core.model")
@CommandScan(basePackages = "com.anton.shell")
@Import({UserManagement.class, MarketApplication.class, PortfolioApplication.class, PokemonTrader.class})
public class ShellUiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShellUiApplication.class, args);
	}

}
