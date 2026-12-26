package com.sebastianauth.financeapp.wealth;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.mockito.Mockito.when;

@QuarkusTest
class WealthControllerTest {

    @InjectMock
    WealthService service;

    @Test
    void returnsChronologicalWealthEntries() {
        when(service.findAllChronological()).thenReturn(List.of(
                new WealthEntryReadDto(
                        LocalDate.of(2023, 8, 1),
                        new BigDecimal("5269.00"),
                        "EUR"
                )
        ));

        given()
                .when().get("/api/wealth")
                .then()
                .statusCode(200)
                .body("[0].date", org.hamcrest.Matchers.is("2023-08-01"))
                .body("[0].amount", org.hamcrest.Matchers.is("5269.00"))
                .body("[0].currency", org.hamcrest.Matchers.is("EUR"));
    }

    @Test
    void returnsEmptyArrayWhenNoEntriesExist() {
        when(service.findAllChronological()).thenReturn(List.of());

        given()
                .when().get("/api/wealth")
                .then()
                .statusCode(200)
                .body("$", org.hamcrest.Matchers.empty());
    }

    @Test
    void returnsServerErrorWhenWealthDataIsInvalid() {
        when(service.findAllChronological()).thenThrow(new IllegalStateException("invalid wealth data"));

        given()
                .when().get("/api/wealth")
                .then()
                .statusCode(500);
    }
}
