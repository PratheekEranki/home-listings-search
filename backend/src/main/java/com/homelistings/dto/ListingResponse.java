package com.homelistings.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Outbound DTO returned to the React frontend.
 * Flattens the Listing entity and includes price history for the detail page.
 */
@Data
@Builder
public class ListingResponse {

    private Long id;

    // Address
    private String streetAddress;
    private String city;
    private String state;
    private String zip;

    // Property details
    private BigDecimal price;
    private Integer bedrooms;
    private BigDecimal bathrooms;
    private Integer sqft;
    private Integer yearBuilt;
    private String propertyType;

    // Geo
    private BigDecimal lat;
    private BigDecimal lon;

    // Metadata
    private LocalDate listDate;
    private String status;
    private String description;
    private String imageUrl;

    // Price history (populated on detail endpoint only)
    private List<PriceHistoryEntry> priceHistory;

    @Data
    @Builder
    public static class PriceHistoryEntry {
        private BigDecimal price;
        private LocalDate effectiveDate;
        private String changeReason;
    }
}
