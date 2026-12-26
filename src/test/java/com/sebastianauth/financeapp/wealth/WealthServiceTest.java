package com.sebastianauth.financeapp.wealth;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WealthServiceTest {

    @Test
    void mapsEntriesToReadDtos() {
        WealthEntryRepository repository = mock(WealthEntryRepository.class);
        when(repository.findAllByOrderByObservedOnAsc()).thenReturn(List.of(
                new WealthEntry(
                        UUID.randomUUID(),
                        LocalDate.of(2023, 8, 1),
                        new BigDecimal("5269.0000"),
                        "EUR",
                        "JIRA-FIN-1/wealth.csv"
                )
        ));

        WealthService service = new WealthService(repository);

        assertEquals(List.of(new WealthEntryReadDto(
                LocalDate.of(2023, 8, 1),
                new BigDecimal("5269.0000"),
                "EUR"
        )), service.findAllChronological());
    }

    @Test
    void returnsEmptyListWhenNoEntriesExist() {
        WealthEntryRepository repository = mock(WealthEntryRepository.class);
        when(repository.findAllByOrderByObservedOnAsc()).thenReturn(List.of());

        assertTrue(new WealthService(repository).findAllChronological().isEmpty());
    }
}
