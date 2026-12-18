package org.formation.proxibanque.service;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.PlacementCreateDto;
import org.formation.proxibanque.dto.PlacementDto;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.Compte;
import org.formation.proxibanque.entity.Placement;
import org.formation.proxibanque.exception.MetierException;
import org.formation.proxibanque.mapper.PlacementMapper;
import org.formation.proxibanque.repository.ClientRepository;
import org.formation.proxibanque.repository.PlacementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PatrimoineServiceImpl implements PatrimoineService {

    private final ClientRepository clientRepository;
    private final PlacementRepository placementRepository;
    private final PlacementMapper mapper;

    @Override
    @Transactional
    public PlacementDto placer(Long clientId, PlacementCreateDto dto) {
        if (!List.of("PARIS", "NEW_YORK", "TOKYO").contains(dto.bourse())) {
            throw new IllegalArgumentException("La bourse doit être PARIS, NEW_YORK ou TOKYO");
        }
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new MetierException("Client introuvable : " + clientId));
        if (!client.estFortune()) {
            throw new MetierException("Le client n'est pas fortuné");
        }
        Compte compte = null;
        for (Compte c : client.getComptes()) {
            if (c.getId().equals(dto.compteId())) {
                compte = c;
            }
        }
        if (compte == null) {
            throw new IllegalArgumentException("Ce compte n'appartient pas au client");
        }
        compte.debiter(dto.montant());
        Placement placement = new Placement(dto.bourse(), dto.montant(), LocalDate.now());
        client.ajouterPlacement(placement);
        Placement saved = placementRepository.save(placement);
        return mapper.toDto(saved);
    }
}
