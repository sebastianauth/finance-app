package com.sebastianauth.financeapp.wealth;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WealthEntryRepository extends JpaRepository<WealthEntry, UUID> {

    List<WealthEntry> findAllByOrderByObservedOnAsc();
}
