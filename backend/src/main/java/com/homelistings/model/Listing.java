package com.homelistings.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Core listing entity. Each row represents a single property on the market.
 * Indexed on city/state/price/bedrooms/lat/lon for fast filtered search.
 */
@Entity
@Table(
    name = "listings",
    indexes = {
        @Index(name = "idx_listings_city_state",  columnList = "city, state"),
        @Index(name = "idx_listings_price",        columnList = "price"),
        @Index(name = "idx_listings_bedrooms",     columnList = "bedrooms"),
        @Index(name = "idx_listings_lat_lon",      columnList = "lat, lon"),
        @Index(name = "idx_listings_status",       columnList = "status"),
        @Index(name = "idx_listings_zip",          columnList = "zip")
    }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Address ---
    @Column(nullable = false, length = 255)
    private String streetAddress;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 2)
    private String state;

    @Column(nullable = false, length = 10)
    private String zip;

    // --- Property details ---
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer bedrooms;

    @Column(nullable = false, precision = 3, scale = 1)
    private BigDecimal bathrooms;

    @Column(nullable = false)
    private Integer sqft;

    @Column(nullable = false)
    private Integer yearBuilt;

    @Column(length = 50)
    private String propertyType;   // SINGLE_FAMILY, CONDO, TOWNHOUSE, MULTI_FAMILY

    // --- Geo coordinates for map / bounding-box queries ---
    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal lat;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal lon;

    // --- Listing metadata ---
    @Column(nullable = false)
    private LocalDate listDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ListingStatus status;

    @Column(length = 2000)
    private String description;

    @Column(length = 512)
    private String imageUrl;

    // --- Price history (one-to-many) ---
    @OneToMany(mappedBy = "listing", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PriceHistory> priceHistory = new ArrayList<>();
}
