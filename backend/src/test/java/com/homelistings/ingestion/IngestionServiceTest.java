package com.homelistings.ingestion;

import com.homelistings.model.Listing;
import com.homelistings.repository.ListingRepository;
import com.homelistings.service.IngestionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IngestionServiceTest {

    @Mock  private ListingRepository listingRepository;
    @InjectMocks private IngestionService ingestionService;

    private static final String SAMPLE_CSV =
        "street_address,city,state,zip,price,bedrooms,bathrooms,sqft,year_built,property_type,lat,lon,list_date,status,description,image_url\n" +
        "123 Elm St,Austin,TX,78701,450000,3,2.0,1500,2015,SINGLE_FAMILY,30.267153,-97.743061,2024-03-01,ACTIVE,Nice house,\n" +
        "456 Pine Ave,Austin,TX,78702,675000,4,3.0,2200,2010,SINGLE_FAMILY,30.271129,-97.740979,2024-03-05,ACTIVE,Great location,\n";

    @Test
    void ingestFromReader_parsesAndSavesAllRows() throws IOException {
        when(listingRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        int count = ingestionService.ingestFromReader(new StringReader(SAMPLE_CSV));

        assertThat(count).isEqualTo(2);
        verify(listingRepository, atLeastOnce()).saveAll(anyList());
    }

    @Test
    void ingestFromReader_capturesListingFields() throws IOException {
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Listing>> captor = ArgumentCaptor.forClass(List.class);
        when(listingRepository.saveAll(captor.capture())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingestFromReader(new StringReader(SAMPLE_CSV));

        List<Listing> saved = captor.getValue();
        assertThat(saved).isNotEmpty();
        Listing first = saved.get(0);
        assertThat(first.getCity()).isEqualTo("Austin");
        assertThat(first.getBedrooms()).isEqualTo(3);
    }

    @Test
    void ingestFromReader_skipsMalformedRows() throws IOException {
        String csvWithBadRow =
            "street_address,city,state,zip,price,bedrooms,bathrooms,sqft,year_built,property_type,lat,lon,list_date,status\n" +
            "123 Good St,Seattle,WA,98101,500000,2,1.0,1200,2000,SINGLE_FAMILY,47.606209,-122.332069,2024-01-01,ACTIVE\n" +
            "BAD_ROW,,,,NOT_A_NUMBER,,,,,,,,,\n";

        when(listingRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        int count = ingestionService.ingestFromReader(new StringReader(csvWithBadRow));

        // Only the valid row should be counted
        assertThat(count).isEqualTo(1);
    }
}
