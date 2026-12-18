package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.PlacementCreateDto;
import org.formation.proxibanque.dto.PlacementDto;
import org.formation.proxibanque.entity.Client;

public interface PatrimoineService {

    boolean estFortune(Client client);
    PlacementDto placer(Long clientId, PlacementCreateDto dto);
}
