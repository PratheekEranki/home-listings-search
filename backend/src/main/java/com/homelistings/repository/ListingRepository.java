package com.homelistings.repository;

import com.homelistings.model.Listing;
import com.homelistings.model.ListingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * JPA repository for Listing entities.
 * Custom JPQL queries support the search API's filtering combinations.
 */
@Repository
public interface ListingRepository extends JpaRepository<Listing, Long> {

    // --- Basic filters ---

    List<Listing> findByStatus(ListingStatus status);

    Page<Listing> findByCityIgnoreCaseAndStateIgnoreCase(String city, String state, Pageable pageable);

    Page<Listing> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    Page<Listing> findByBedroomsGreaterThanEqual(Integer minBedrooms, Pageable pageable);

    // --- Bounding-box query for map viewport ---
    @Query("""
        SELECT l FROM Listing l
        WHERE l.lat BETWEEN :latMin AND :latMax
          AND l.lon BETWEEN :lonMin AND :lonMax
          AND l.status = 'ACTIVE'
        """)
    List<Listing> findByLatBetweenAndLonBetween(
        @Param("latMin") BigDecimal latMin,
        @Param("latMax") BigDecimal latMax,
        @Param("lonMin") BigDecimal lonMin,
        @Param("lonMax") BigDecimal lonMax
    );

    // --- Combined search query used by SearchService ---
    @Query("""
        SELECT l FROM Listing l
        WHERE (:city IS NULL OR LOWER(l.city) = LOWER(:city))
          AND (:state IS NULL OR LOWER(l.state) = LOWER(:state))
          AND (:minPrice IS NULL OR l.price >= :minPrice)
          AND (:maxPrice IS NULL OR l.price <= :maxPrice)
          AND (:minBeds IS NULL OR l.bedrooms >= :minBeds)
          AND (:maxBeds IS NULL OR l.bedrooms <= :maxBeds)
          AND (:minSqft IS NULL OR l.sqft >= :minSqft)
          AND (:propertyType IS NULL OR l.propertyType = :propertyType)
          AND (:latMin IS NULL OR l.lat >= :latMin)
          AND (:latMax IS NULL OR l.lat <= :latMax)
          AND (:lonMin IS NULL OR l.lon >= :lonMin)
          AND (:lonMax IS NULL OR l.lon <= :lonMax)
          AND l.status = 'ACTIVE'
        ORDER BY l.listDate DESC
        """)
    Page<Listing> searchListings(
        @Param("city")         String city,
        @Param("state")        String state,
        @Param("minPrice")     BigDecimal minPrice,
        @Param("maxPrice")     BigDecimal maxPrice,
        @Param("minBeds")      Integer minBeds,
        @Param("maxBeds")      Integer maxBeds,
        @Param("minSqft")      Integer minSqft,
        @Param("propertyType") String propertyType,
        @Param("latMin")       BigDecimal latMin,
        @Param("latMax")       BigDecimal latMax,
        @Param("lonMin")       BigDecimal lonMin,
        @Param("lonMax")       BigDecimal lonMax,
        Pageable pageable
    );

    // --- Count for seeder check ---
    long count();
}
