package com.homelistings.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Request body for POST /api/search.
 * All fields are optional; null means "no filter on this field".
 */
@Data
public class SearchRequest {

    private String city;
    private String state;

    private BigDecimal minPrice;
    private BigDecimal maxPrice;

    private Integer minBedrooms;
    private Integer maxBedrooms;

    private Integer minSqft;
    private String propertyType;  // SINGLE_FAMILY, CONDO, TOWNHOUSE, MULTI_FAMILY

    // Map viewport bounding box
    private BigDecimal latMin;
    private BigDecimal latMax;
    private BigDecimal lonMin;
    private BigDecimal lonMax;

    // Pagination
    private int page = 0;
    private int size = 20;
    private String sortBy = "listDate";  // listDate | price | sqft
}
