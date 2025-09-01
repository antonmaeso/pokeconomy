package com.anton.core.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "market_entry",
    uniqueConstraints = @UniqueConstraint(name = "uq_market_item", columnNames = {"market_id","item_key"}),
    indexes = {
        @Index(name = "idx_market_entry_market", columnList = "market_id"),
        @Index(name = "idx_market_entry_item", columnList = "item_key")
    }
)
@Data
@NoArgsConstructor
public class MarketEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "market_id", nullable = false)
    private Market market;

    @Column(name = "item_key", nullable = false, length = 200)
    private long itemKey;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "price", nullable = false)
    private double price;

    public MarketEntry(Market market, long itemKey, int quantity, double price) {
        this.market = market;
        this.itemKey = itemKey;
        this.quantity = quantity;
        this.price = price;
    }

    public String toString() {
        return "MarketEntry{id=" + id + ", market=" + (market != null ? market.getId() : null) + ", itemKey=" + itemKey + ", quantity=" + quantity + "}";
    }
}

