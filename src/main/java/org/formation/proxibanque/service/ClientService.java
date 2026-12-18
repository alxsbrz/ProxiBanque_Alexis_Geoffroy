package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;
import org.formation.proxibanque.dto.ClientUpdateDto;

public interface ClientService {

    ClientDto creerClient(ClientCreateDto dto);
    ClientDto lireClient(Long id);
    ClientDto modifierClient(Long id, ClientUpdateDto dto);
    void supprimerClient(Long id);
}
