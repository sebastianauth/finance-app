package com.sebastianauth.financeapp;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
class FinanceApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void healthEndpointResponds() {
        given()
                .when().get("/q/health")
                .then()
                .statusCode(200);
    }
}
