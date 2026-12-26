package com.sebastianauth.financeapp.wealth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WealthController.class)
class WealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WealthService service;

    @Test
    void returnsChronologicalWealthEntries() throws Exception {
        when(service.findAllChronological()).thenReturn(List.of(
                new WealthEntryReadDto(
                        LocalDate.of(2023, 8, 1),
                        new BigDecimal("5269.00"),
                        "EUR"
                )
        ));

        mockMvc.perform(get("/api/wealth"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$[0].date").value("2023-08-01"))
                .andExpect(jsonPath("$[0].amount").value("5269.00"))
                .andExpect(jsonPath("$[0].currency").value("EUR"));
    }

    @Test
    void returnsEmptyArrayWhenNoEntriesExist() throws Exception {
        when(service.findAllChronological()).thenReturn(List.of());

        mockMvc.perform(get("/api/wealth"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
