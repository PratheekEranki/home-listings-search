package com.homelistings.service;

import com.homelistings.dto.SearchRequest;
import com.homelistings.dto.SearchResponse;
import com.homelistings.model.Listing;
import com.homelistings.model.ListingStatus;
import com.homelistings.repository.ListingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock  private ListingRepository listingRepository;
    @InjectMocks private SearchService searchService;

    private Listing sampleListing() {
        return Listing.builder()
            .id(1L)
            .streetAddress("456 Oak Ave")
            .city("Portland")
            .state("OR")
            .zip("97201")
            .price(new BigDecimal("620000"))
            .bedrooms(3)
            .bathrooms(new BigDecimal("2.0"))
            .sqft(1600)
            .yearBuilt(2010)
            .propertyType("SINGLE_FAMILY")
            .lat(new BigDecimal("45.523064"))
            .lon(new BigDecimal("-122.676483"))
            .listDate(LocalDate.now())
            .status(ListingStatus.ACTIVE)
            .build();
    }

    @Test
    void search_returnsCorrectPageSize() {
        when(listingRepository.searchListings(
            any(), any(), any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(sampleListing())));

        SearchRequest req = new SearchRequest();
        req.setCity("Portland");
        req.setState("OR");

        SearchResponse response = searchService.search(req);

        assertThat(response.getListings()).hasSize(1);
        assertThat(response.getTotalElements()).isEqualTo(1);
    }

    @Test
    void search_priceRangeFilter_passedToRepository() {
        when(listingRepository.searchListings(
            any(), any(), eq(new BigDecimal("400000")), eq(new BigDecimal("800000")),
            any(), any(), any(), any(), any(), any(), any(), any(), any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(sampleListing())));

        SearchRequest req = new SearchRequest();
        req.setMinPrice(new BigDecimal("400000"));
        req.setMaxPrice(new BigDecimal("800000"));

        SearchResponse response = searchService.search(req);

        assertThat(response.getListings()).isNotEmpty();
    }

    @Test
    void search_emptyFilters_returnsEmptyPage() {
        when(listingRepository.searchListings(
            any(), any(), any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of()));

        SearchResponse response = searchService.search(new SearchRequest());

        assertThat(response.getListings()).isEmpty();
        assertThat(response.getTotalElements()).isEqualTo(0);
    }
}
