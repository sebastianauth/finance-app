package com.sebastianauth.financeapp.wealth;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class WealthServiceTest {

    @Test
    void mapsEntriesToReadDtos() {
        WealthEntryRepository repository = org.mockito.Mockito.mock(WealthEntryRepository.class);
        org.mockito.Mockito.when(repository.findAllByOrderByObservedOnAsc()).thenReturn(List.of(
                new WealthEntry(
                        UUID.randomUUID(),
                        LocalDate.of(2023, 8, 1),
                        new BigDecimal("5269.0000"),
                        "EUR",
                        "JIRA-FIN-1/wealth.csv"
                )
        ));

        WealthService service = new WealthService(repository);

        assertThat(service.findAllChronological()).containsExactly(
                new WealthEntryReadDto(
                        LocalDate.of(2023, 8, 1),
                        new BigDecimal("5269.0000"),
                        "EUR"
                )
        );
    }

    @Test
    void returnsEmptyListWhenNoEntriesExist() {
        WealthEntryRepository repository = org.mockito.Mockito.mock(WealthEntryRepository.class);
        org.mockito.Mockito.when(repository.findAllByOrderByObservedOnAsc()).thenReturn(List.of());

        assertThat(new WealthService(repository).findAllChronological()).isEmpty();
    }
}
