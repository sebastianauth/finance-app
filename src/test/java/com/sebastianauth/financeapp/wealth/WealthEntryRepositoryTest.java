package com.sebastianauth.financeapp.wealth;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class WealthEntryRepositoryTest {

    @Inject
    WealthEntryRepository repository;

    @BeforeEach
    @Transactional
    void clearEntries() {
        repository.deleteAll();
    }

    @Test
    @Transactional
    void findsEntriesChronologically() {
        repository.persist(new WealthEntry(
                UUID.randomUUID(),
                LocalDate.of(2024, 2, 1),
                new BigDecimal("120.0000"),
                "EUR",
                "test"
        ));
        repository.persist(new WealthEntry(
                UUID.randomUUID(),
                LocalDate.of(2023, 1, 1),
                new BigDecimal("100.0000"),
                "EUR",
                "test"
        ));
        repository.flush();

        assertEquals(
                java.util.List.of(LocalDate.of(2023, 1, 1), LocalDate.of(2024, 2, 1)),
                repository.findAllByOrderByObservedOnAsc().stream()
                        .map(WealthEntry::getObservedOn)
                        .toList()
        );
    }

    @Test
    @Transactional
    void mapsFixedPointAmountAndSource() {
        WealthEntry saved = new WealthEntry(
                UUID.randomUUID(),
                LocalDate.of(2025, 3, 4),
                new BigDecimal("5269.0000"),
                "EUR",
                "JIRA-FIN-1/wealth.csv"
        );
        repository.persist(saved);
        repository.flush();

        WealthEntry reloaded = repository.findById(saved.getId());
        assertEquals(0, reloaded.getAmount().compareTo(new BigDecimal("5269.0000")));
        assertEquals("EUR", reloaded.getCurrency());
        assertEquals("JIRA-FIN-1/wealth.csv", reloaded.getSource());
    }
}
