package com.homelistings.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Paginated wrapper around search results.
 */
@Data
@Builder
public class SearchResponse {
    private List<ListingResponse> listings;
    private long totalElements;
    private int totalPages;
    private int currentPage;
    private int pageSize;
}
