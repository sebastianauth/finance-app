package com.sebastianauth.financeapp.wealth;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WealthEntryReadDto(
        LocalDate date,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal amount,
        String currency
) {
}
