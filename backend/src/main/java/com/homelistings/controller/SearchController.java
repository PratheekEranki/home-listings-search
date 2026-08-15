package com.homelistings.controller;

import com.homelistings.dto.SearchRequest;
import com.homelistings.dto.SearchResponse;
import com.homelistings.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * POST /api/search — primary search endpoint.
 * Accepts a flexible filter object; returns a paginated list of matching listings.
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Property search with multi-field filtering and pagination")
public class SearchController {

    private final SearchService searchService;

    @PostMapping
    @Operation(
        summary = "Search listings",
        description = "Filter by city, state, price range, bedrooms, sqft, property type, and map viewport bounding box."
    )
    public ResponseEntity<SearchResponse> search(@RequestBody @Valid SearchRequest request) {
        SearchResponse response = searchService.search(request);
        return ResponseEntity.ok(response);
    }
}
