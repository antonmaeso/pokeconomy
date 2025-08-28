package com.anton.core.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pokemon {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String type;
    private Integer level;

    private long location;
    
    public Pokemon(String name, String type, Integer level) {
        this.name = name;
        this.type = type;
        this.level = level;
    }

    public String toString()
    {
        return "Pokemon{id=" + id + ", name=" + name + ", type=" + type + ", level=" + level + "}";
    }
}