package org.formation.proxibanque.service;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.PlacementCreateDto;
import org.formation.proxibanque.dto.PlacementDto;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.Compte;
import org.formation.proxibanque.entity.Placement;
import org.formation.proxibanque.exception.ClientNonFortuneException;
import org.formation.proxibanque.exception.IntrouvableException;
import org.formation.proxibanque.mapper.PlacementMapper;
import org.formation.proxibanque.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class PatrimoineServiceImpl implements PatrimoineService {

    public static final double SEUIL_FORTUNE = 500000;

    private final ClientRepository repository;
    private final PlacementMapper mapper;

    @Override
    public boolean estFortune(Client client) {
        return client.getAvoirs() > SEUIL_FORTUNE;
    }

    @Override
    @Transactional
    public PlacementDto placer(Long clientId, PlacementCreateDto dto) {
        Client client = repository.findById(clientId)
                .orElseThrow(() -> new IntrouvableException("Client introuvable : " + clientId));
        if (!estFortune(client)) {
            throw new ClientNonFortuneException("Le client n'est pas fortuné");
        }
        Compte compte = client.getComptes().stream()
                .filter(c -> dto.compteId().equals(c.getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Ce compte n'appartient pas au client"));
        compte.debiter(dto.montant());
        Placement placement = new Placement(dto.bourse(), dto.montant(), LocalDate.now());
        client.ajouterPlacement(placement);
        repository.flush();
        return mapper.toDto(placement);
    }
}
