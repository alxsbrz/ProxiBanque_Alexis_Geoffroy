package org.formation.proxibanque.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;
import org.formation.proxibanque.dto.ClientUpdateDto;
import org.formation.proxibanque.service.ClientService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ClientDto creer(@RequestBody @Valid ClientCreateDto dto) {
        return service.creerClient(dto);
    }

    @GetMapping("{id}")
    ClientDto lire(@PathVariable Long id) {
        return service.lireClient(id);
    }

    @PatchMapping("{id}")
    ClientDto modifier(@PathVariable Long id, @RequestBody ClientUpdateDto dto) {
        return service.modifierClient(id, dto);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void supprimer(@PathVariable Long id) {
        service.supprimerClient(id);
    }
}
