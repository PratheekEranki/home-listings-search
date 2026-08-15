package com.homelistings.controller;

import com.homelistings.dto.ListingResponse;
import com.homelistings.service.ListingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CRUD endpoints for individual property listings.
 * GET /api/listings       — all listings (dev/admin use)
 * GET /api/listings/{id}  — single listing with price history (detail page)
 */
@RestController
@RequestMapping("/api/listings")
@RequiredArgsConstructor
@Tag(name = "Listings", description = "CRUD operations for property listings")
public class ListingsController {

    private final ListingService listingService;

    @GetMapping
    @Operation(summary = "Get all listings", description = "Returns all listings. For admin/debug use; prefer /api/search for filtered queries.")
    public ResponseEntity<List<ListingResponse>> getAll() {
        return ResponseEntity.ok(listingService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get listing by ID", description = "Returns full listing detail including price history.")
    public ResponseEntity<ListingResponse> getById(@PathVariable Long id) {
        return listingService.getById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
