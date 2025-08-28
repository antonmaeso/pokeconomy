package com.anton.core.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "portfolio_entry",
    uniqueConstraints = @UniqueConstraint(name = "uq_portfolio_item", columnNames = {"portfolio_id","item_key"}),
    indexes = {
        @Index(name = "idx_portfolio_entry_portfolio", columnList = "portfolio_id"),
        @Index(name = "idx_portfolio_entry_item", columnList = "item_key")
    }
)
@Data
@NoArgsConstructor
public class PortfolioEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                           // Primary key

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "portfolio_id", nullable = false)
    private Portfolio portfolio;

    @Column(name = "item_key", nullable = false, length = 200)
    private long itemKey;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    public PortfolioEntry(Portfolio portfolio, long itemKey, int quantity) {
        this.portfolio = portfolio;
        this.itemKey = itemKey;
        this.quantity = quantity;
    }
}

