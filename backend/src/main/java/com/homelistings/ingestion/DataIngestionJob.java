package com.homelistings.ingestion;

import com.homelistings.repository.ListingRepository;
import com.homelistings.service.IngestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Dual-purpose bean:
 *   1. CommandLineRunner — seeds the DB on startup from data/listings_seed.csv (if empty).
 *   2. @Scheduled job — runs nightly at 2 AM to pull refreshed data from a public dataset URL.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataIngestionJob implements CommandLineRunner {

    private final IngestionService ingestionService;
    private final ListingRepository listingRepository;

    @Value("${ingestion.seed-csv-path:data/listings_seed.csv}")
    private String seedCsvPath;

    @Value("${ingestion.external-url:}")
    private String externalDataUrl;

    // --- Seed on startup ---

    @Override
    public void run(String... args) throws Exception {
        if (listingRepository.count() > 0) {
            log.info("Database already seeded ({} listings). Skipping seed.", listingRepository.count());
            return;
        }

        log.info("Database is empty — seeding from {}", seedCsvPath);

        // Try classpath first (e.g., src/main/resources/data/listings_seed.csv)
        Path seedPath = Paths.get(seedCsvPath);
        if (Files.exists(seedPath)) {
            try (Reader reader = Files.newBufferedReader(seedPath, StandardCharsets.UTF_8)) {
                int count = ingestionService.ingestFromReader(reader);
                log.info("Seeded database with {} listings from filesystem.", count);
            }
        } else {
            log.warn("Seed CSV not found at {}. Skipping initial seed. " +
                     "Place listings_seed.csv in the data/ directory and restart.", seedCsvPath);
        }
    }

    // --- Nightly refresh from external source ---

    /**
     * Runs every day at 2:00 AM server time.
     * Fetches a publicly-available property dataset CSV (configure via ingestion.external-url).
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void runNightlyIngestion() {
        if (externalDataUrl == null || externalDataUrl.isBlank()) {
            log.debug("No external data URL configured — skipping nightly ingestion.");
            return;
        }

        log.info("Starting nightly ingestion from {}", externalDataUrl);
        try {
            URL url = new URL(externalDataUrl);
            try (Reader reader = new InputStreamReader(url.openStream(), StandardCharsets.UTF_8)) {
                int count = ingestionService.ingestFromReader(reader);
                log.info("Nightly ingestion complete — {} new listings imported.", count);
            }
        } catch (IOException e) {
            log.error("Nightly ingestion failed: {}", e.getMessage(), e);
        }
    }
}
