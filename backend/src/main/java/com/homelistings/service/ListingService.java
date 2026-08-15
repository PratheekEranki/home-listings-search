package com.homelistings.service;

import com.homelistings.dto.ListingResponse;
import com.homelistings.model.Listing;
import com.homelistings.model.PriceHistory;
import com.homelistings.repository.ListingRepository;
import com.homelistings.repository.PriceHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Handles single-listing CRUD operations and detail fetching.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ListingService {

    private final ListingRepository listingRepository;
    private final PriceHistoryRepository priceHistoryRepository;

    public Optional<ListingResponse> getById(Long id) {
        return listingRepository.findById(id)
            .map(listing -> toResponse(listing, true));  // include price history on detail
    }

    public List<ListingResponse> getAll() {
        return listingRepository.findAll().stream()
            .map(l -> toResponse(l, false))
            .collect(Collectors.toList());
    }

    // --- Mapper ---

    public static ListingResponse toResponse(Listing l, boolean includePriceHistory) {
        ListingResponse.ListingResponseBuilder builder = ListingResponse.builder()
            .id(l.getId())
            .streetAddress(l.getStreetAddress())
            .city(l.getCity())
            .state(l.getState())
            .zip(l.getZip())
            .price(l.getPrice())
            .bedrooms(l.getBedrooms())
            .bathrooms(l.getBathrooms())
            .sqft(l.getSqft())
            .yearBuilt(l.getYearBuilt())
            .propertyType(l.getPropertyType())
            .lat(l.getLat())
            .lon(l.getLon())
            .listDate(l.getListDate())
            .status(l.getStatus() != null ? l.getStatus().name() : null)
            .description(l.getDescription())
            .imageUrl(l.getImageUrl());

        if (includePriceHistory && l.getPriceHistory() != null) {
            builder.priceHistory(
                l.getPriceHistory().stream()
                    .map(ph -> ListingResponse.PriceHistoryEntry.builder()
                        .price(ph.getPrice())
                        .effectiveDate(ph.getEffectiveDate())
                        .changeReason(ph.getChangeReason())
                        .build())
                    .collect(Collectors.toList())
            );
        }

        return builder.build();
    }
}
