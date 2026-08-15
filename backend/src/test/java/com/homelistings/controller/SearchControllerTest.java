package com.homelistings.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.homelistings.dto.ListingResponse;
import com.homelistings.dto.SearchRequest;
import com.homelistings.dto.SearchResponse;
import com.homelistings.service.SearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SearchController.class)
class SearchControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean  private SearchService searchService;

    @Test
    void search_returnsOkWithResults() throws Exception {
        // Arrange
        ListingResponse listing = ListingResponse.builder()
            .id(1L)
            .streetAddress("123 Main St")
            .city("Seattle")
            .state("WA")
            .zip("98101")
            .price(new BigDecimal("750000"))
            .bedrooms(3)
            .bathrooms(new BigDecimal("2.0"))
            .sqft(1800)
            .yearBuilt(2005)
            .propertyType("SINGLE_FAMILY")
            .lat(new BigDecimal("47.606209"))
            .lon(new BigDecimal("-122.332069"))
            .listDate(LocalDate.now())
            .status("ACTIVE")
            .build();

        SearchResponse mockResponse = SearchResponse.builder()
            .listings(List.of(listing))
            .totalElements(1)
            .totalPages(1)
            .currentPage(0)
            .pageSize(20)
            .build();

        when(searchService.search(any(SearchRequest.class))).thenReturn(mockResponse);

        // Act + Assert
        SearchRequest request = new SearchRequest();
        request.setCity("Seattle");
        request.setState("WA");
        request.setMinPrice(new BigDecimal("500000"));
        request.setMaxPrice(new BigDecimal("1000000"));

        mockMvc.perform(post("/api/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.listings[0].city").value("Seattle"))
            .andExpect(jsonPath("$.listings[0].price").value(750000));
    }

    @Test
    void search_withNullFilters_returnsOk() throws Exception {
        when(searchService.search(any(SearchRequest.class))).thenReturn(
            SearchResponse.builder().listings(List.of()).totalElements(0).totalPages(0).currentPage(0).pageSize(20).build()
        );

        mockMvc.perform(post("/api/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void search_boundingBoxQuery_returnsOk() throws Exception {
        when(searchService.search(any(SearchRequest.class))).thenReturn(
            SearchResponse.builder().listings(List.of()).totalElements(0).totalPages(0).currentPage(0).pageSize(20).build()
        );

        SearchRequest request = new SearchRequest();
        request.setLatMin(new BigDecimal("47.5"));
        request.setLatMax(new BigDecimal("47.7"));
        request.setLonMin(new BigDecimal("-122.4"));
        request.setLonMax(new BigDecimal("-122.2"));

        mockMvc.perform(post("/api/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk());
    }
}
