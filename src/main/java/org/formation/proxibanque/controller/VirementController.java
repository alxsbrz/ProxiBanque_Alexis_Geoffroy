package org.formation.proxibanque.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.VirementDto;
import org.formation.proxibanque.service.VirementService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("virements")
@RequiredArgsConstructor
public class VirementController {

    private final VirementService service;

    @PostMapping
    void virement(@RequestBody @Valid VirementDto dto) {
        service.virement(dto.sourceId(), dto.destinationId(), dto.montant());
    }
}
