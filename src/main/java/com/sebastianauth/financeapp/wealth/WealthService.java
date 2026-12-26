package com.sebastianauth.financeapp.wealth;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class WealthService {

    private final WealthEntryRepository repository;

    public WealthService(WealthEntryRepository repository) {
        this.repository = repository;
    }

    public List<WealthEntryReadDto> findAllChronological() {
        return repository.findAllByOrderByObservedOnAsc().stream()
                .map(this::toDto)
                .toList();
    }

    private WealthEntryReadDto toDto(WealthEntry entry) {
        Objects.requireNonNull(entry.getObservedOn(), "wealth entry date must not be null");
        Objects.requireNonNull(entry.getAmount(), "wealth entry amount must not be null");
        if (entry.getCurrency() == null || entry.getCurrency().isBlank()) {
            throw new IllegalStateException("wealth entry currency must not be blank");
        }
        return new WealthEntryReadDto(
                entry.getObservedOn(),
                entry.getAmount(),
                entry.getCurrency()
        );
    }
}
