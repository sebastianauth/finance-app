package com.sebastianauth.financeapp.wealth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class WealthEntryRepositoryTest {

    @Autowired
    private WealthEntryRepository repository;

    @Test
    void findsEntriesChronologically() {
        repository.save(new WealthEntry(
                UUID.randomUUID(),
                LocalDate.of(2024, 2, 1),
                new BigDecimal("120.0000"),
                "EUR",
                "test"
        ));
        repository.save(new WealthEntry(
                UUID.randomUUID(),
                LocalDate.of(2023, 1, 1),
                new BigDecimal("100.0000"),
                "EUR",
                "test"
        ));

        assertThat(repository.findAllByOrderByObservedOnAsc())
                .extracting(WealthEntry::getObservedOn)
                .containsExactly(
                        LocalDate.of(2023, 1, 1),
                        LocalDate.of(2024, 2, 1)
                );
    }

    @Test
    void mapsFixedPointAmountAndSource() {
        WealthEntry saved = repository.saveAndFlush(new WealthEntry(
                UUID.randomUUID(),
                LocalDate.of(2025, 3, 4),
                new BigDecimal("5269.0000"),
                "EUR",
                "JIRA-FIN-1/wealth.csv"
        ));

        WealthEntry reloaded = repository.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getAmount()).isEqualByComparingTo("5269.0000");
        assertThat(reloaded.getCurrency()).isEqualTo("EUR");
        assertThat(reloaded.getSource()).isEqualTo("JIRA-FIN-1/wealth.csv");
    }
}
