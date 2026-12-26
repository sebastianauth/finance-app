package com.sebastianauth.financeapp.wealth;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wealth")
public class WealthController {

    private final WealthService service;

    public WealthController(WealthService service) {
        this.service = service;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<WealthEntryReadDto> findAll() {
        return service.findAllChronological();
    }
}
