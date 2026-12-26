package com.sebastianauth.financeapp.wealth;

import com.sebastianauth.financeapp.PostgresTestProfile;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@QuarkusTest
@TestProfile(PostgresTestProfile.class)
class WealthPostgresConstraintTest {

    @Inject
    WealthEntryRepository repository;

    @Test
    @Transactional
    void rejectsDuplicateObservedDateAndCurrency() {
        LocalDate observedOn = LocalDate.of(2099, 1, 1);
        repository.persistAndFlush(new WealthEntry(
                UUID.randomUUID(), observedOn, new BigDecimal("100.0000"), "EUR", "constraint-test"));

        assertThrows(Exception.class, () -> repository.persistAndFlush(new WealthEntry(
                UUID.randomUUID(), observedOn, new BigDecimal("101.0000"), "EUR", "constraint-test")));
    }

    @Test
    @Transactional
    void rejectsUnsupportedCurrencyFormat() {
        assertThrows(Exception.class, () -> repository.persistAndFlush(new WealthEntry(
                UUID.randomUUID(),
                LocalDate.of(2099, 1, 2),
                new BigDecimal("100.0000"),
                "eur",
                "constraint-test")));
    }

    @Test
    void verifiesLegacySeedCountAndSource() {
        assertEquals(65L, repository.count());
        assertEquals(65L, repository.find("source", "JIRA-FIN-1/wealth.csv").count());
    }
}
