package com.homelistings.service;

import com.homelistings.dto.ListingResponse;
import com.homelistings.dto.SearchRequest;
import com.homelistings.dto.SearchResponse;
import com.homelistings.repository.ListingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

/**
 * Delegates filtered, paginated searches to ListingRepository.
 * Translates SearchRequest → JPQL parameters → SearchResponse DTO.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class SearchService {

    private final ListingRepository listingRepository;

    public SearchResponse search(SearchRequest req) {
        // Determine sort direction
        Sort sort = resolveSort(req.getSortBy());
        Pageable pageable = PageRequest.of(req.getPage(), req.getSize(), sort);

        log.debug("Searching listings: city={}, state={}, price={}-{}, beds={}-{}",
            req.getCity(), req.getState(), req.getMinPrice(), req.getMaxPrice(),
            req.getMinBedrooms(), req.getMaxBedrooms());

        Page<com.homelistings.model.Listing> page = listingRepository.searchListings(
            req.getCity(),
            req.getState(),
            req.getMinPrice(),
            req.getMaxPrice(),
            req.getMinBedrooms(),
            req.getMaxBedrooms(),
            req.getMinSqft(),
            req.getPropertyType(),
            req.getLatMin(),
            req.getLatMax(),
            req.getLonMin(),
            req.getLonMax(),
            pageable
        );

        return SearchResponse.builder()
            .listings(page.getContent().stream()
                .map(l -> ListingService.toResponse(l, false))
                .collect(Collectors.toList()))
            .totalElements(page.getTotalElements())
            .totalPages(page.getTotalPages())
            .currentPage(page.getNumber())
            .pageSize(page.getSize())
            .build();
    }

    private Sort resolveSort(String sortBy) {
        return switch (sortBy != null ? sortBy : "listDate") {
            case "price"    -> Sort.by(Sort.Direction.ASC, "price");
            case "priceDesc"-> Sort.by(Sort.Direction.DESC, "price");
            case "sqft"     -> Sort.by(Sort.Direction.DESC, "sqft");
            default         -> Sort.by(Sort.Direction.DESC, "listDate");
        };
    }
}
