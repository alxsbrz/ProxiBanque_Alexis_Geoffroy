package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;
import org.formation.proxibanque.dto.ClientUpdateDto;

import java.util.Optional;

public interface ClientService {

    ClientDto creerClient(ClientCreateDto dto);
    Optional<ClientDto> lireClient(Long id);
    Optional<ClientDto> modifierClient(Long id, ClientUpdateDto dto);
    boolean supprimerClient(Long id);
}
