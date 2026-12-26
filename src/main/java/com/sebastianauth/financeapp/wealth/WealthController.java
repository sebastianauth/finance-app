package com.sebastianauth.financeapp.wealth;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.inject.Inject;

import java.util.List;

@Path("/api/wealth")
public class WealthController {

    private final WealthService service;

    @Inject
    public WealthController(WealthService service) {
        this.service = service;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<WealthEntryReadDto> findAll() {
        return service.findAllChronological();
    }
}
