package com.anton.shell;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;

@ShellComponent
public class HelloCommand {

    @ShellMethod(key = "help-pokeconomy", value = "Show help information for Pokeconomy")
    public String helpPokeconomy() {
        StringBuilder help = new StringBuilder();
        help.append("Pokeconomy - Pokemon Economy Simulator\n");

        return help.toString();
    }
}