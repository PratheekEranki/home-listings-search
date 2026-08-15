package com.homelistings.service;

import com.homelistings.model.Listing;
import com.homelistings.model.ListingStatus;
import com.homelistings.model.PriceHistory;
import com.homelistings.repository.ListingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses property listing CSVs and batch-saves to PostgreSQL.
 * Called by DataIngestionJob on schedule and by the seeder CommandLineRunner.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class IngestionService {

    private static final int BATCH_SIZE = 500;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ListingRepository listingRepository;

    /**
     * Parses a CSV reader (listings_seed.csv format) and saves all rows.
     * @return count of listings ingested
     */
    @Transactional
    public int ingestFromReader(Reader reader) throws IOException {
        CSVFormat format = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .setIgnoreEmptyLines(true)
            .setTrim(true)
            .build();

        List<Listing> batch = new ArrayList<>(BATCH_SIZE);
        int total = 0;

        try (CSVParser parser = CSVParser.parse(reader, format)) {
            for (CSVRecord record : parser) {
                try {
                    Listing listing = parseRecord(record);
                    batch.add(listing);

                    if (batch.size() >= BATCH_SIZE) {
                        listingRepository.saveAll(batch);
                        total += batch.size();
                        log.info("Ingested {} listings so far...", total);
                        batch.clear();
                    }
                } catch (Exception e) {
                    log.warn("Skipping malformed CSV record #{}: {}", parser.getRecordNumber(), e.getMessage());
                }
            }
        }

        // Flush remaining
        if (!batch.isEmpty()) {
            listingRepository.saveAll(batch);
            total += batch.size();
        }

        log.info("Ingestion complete. Total listings saved: {}", total);
        return total;
    }

    // --- Private helpers ---

    private Listing parseRecord(CSVRecord r) {
        Listing listing = Listing.builder()
            .streetAddress(r.get("street_address"))
            .city(r.get("city"))
            .state(r.get("state"))
            .zip(r.get("zip"))
            .price(new BigDecimal(r.get("price")))
            .bedrooms(Integer.parseInt(r.get("bedrooms")))
            .bathrooms(new BigDecimal(r.get("bathrooms")))
            .sqft(Integer.parseInt(r.get("sqft")))
            .yearBuilt(Integer.parseInt(r.get("year_built")))
            .propertyType(r.get("property_type"))
            .lat(new BigDecimal(r.get("lat")))
            .lon(new BigDecimal(r.get("lon")))
            .listDate(LocalDate.parse(r.get("list_date"), DATE_FMT))
            .status(ListingStatus.valueOf(r.get("status")))
            .description(safeGet(r, "description"))
            .imageUrl(safeGet(r, "image_url"))
            .build();

        // Optionally attach one initial price history entry
        PriceHistory initialEntry = PriceHistory.builder()
            .listing(listing)
            .price(listing.getPrice())
            .effectiveDate(listing.getListDate())
            .changeReason("Initial listing")
            .build();
        listing.getPriceHistory().add(initialEntry);

        return listing;
    }

    private String safeGet(CSVRecord r, String col) {
        try {
            return r.get(col);
        } catch (Exception e) {
            return null;
        }
    }
}
