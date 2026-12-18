package org.formation.proxibanque.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.PlacementCreateDto;
import org.formation.proxibanque.dto.PlacementDto;
import org.formation.proxibanque.service.PatrimoineService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PatrimoineController {

    private final PatrimoineService service;

    @PostMapping("clients/{clientId}/placements")
    @ResponseStatus(HttpStatus.CREATED)
    PlacementDto placer(@PathVariable Long clientId, @RequestBody @Valid PlacementCreateDto dto) {
        return service.placer(clientId, dto);
    }
}
