package com.sebastianauth.financeapp.wealth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_PASSWORD", matches = ".+")
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class WealthPostgresConstraintTest {

    @Autowired
    private WealthEntryRepository repository;

    @Test
    void rejectsDuplicateObservedDateAndCurrency() {
        LocalDate observedOn = LocalDate.of(2099, 1, 1);

        WealthEntry inserted = repository.saveAndFlush(new WealthEntry(
                UUID.randomUUID(),
                observedOn,
                new BigDecimal("100.0000"),
                "EUR",
                "constraint-test"
        ));

        assertThatThrownBy(() -> repository.saveAndFlush(new WealthEntry(
                UUID.randomUUID(),
                observedOn,
                new BigDecimal("101.0000"),
                "EUR",
                "constraint-test"
        ))).isInstanceOf(DataIntegrityViolationException.class);

        repository.deleteById(inserted.getId());
        repository.flush();
    }

    @Test
    void rejectsUnsupportedCurrencyFormat() {
        assertThatThrownBy(() -> repository.saveAndFlush(new WealthEntry(
                UUID.randomUUID(),
                LocalDate.of(2099, 1, 2),
                new BigDecimal("100.0000"),
                "eur",
                "constraint-test"
        ))).isInstanceOf(DataIntegrityViolationException.class);

        repository.flush();
    }

    @Test
    void verifiesLegacySeedCountAndSource() {
        assertThat(repository.count()).isGreaterThanOrEqualTo(65L);
        assertThat(repository.findAllByOrderByObservedOnAsc())
                .filteredOn(entry -> "JIRA-FIN-1/wealth.csv".equals(entry.getSource()))
                .hasSizeGreaterThanOrEqualTo(65);
    }
}
