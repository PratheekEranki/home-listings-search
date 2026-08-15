package com.homelistings.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Records each price change for a listing over time.
 * Used to render the price history chart on the detail page.
 */
@Entity
@Table(
    name = "price_history",
    indexes = {
        @Index(name = "idx_ph_listing_id", columnList = "listing_id"),
        @Index(name = "idx_ph_effective_date", columnList = "effective_date")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PriceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(length = 200)
    private String changeReason;   // e.g. "Price reduction", "Initial listing"
}
