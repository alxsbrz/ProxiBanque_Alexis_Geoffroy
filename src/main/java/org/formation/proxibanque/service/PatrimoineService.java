package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.PlacementCreateDto;
import org.formation.proxibanque.dto.PlacementDto;

public interface PatrimoineService {

    PlacementDto placer(Long clientId, PlacementCreateDto dto);
}
