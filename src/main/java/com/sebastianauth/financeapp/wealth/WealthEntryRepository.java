package com.sebastianauth.financeapp.wealth;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class WealthEntryRepository implements PanacheRepositoryBase<WealthEntry, UUID> {

    public List<WealthEntry> findAllByOrderByObservedOnAsc() {
        return find("order by observedOn").list();
    }
}
