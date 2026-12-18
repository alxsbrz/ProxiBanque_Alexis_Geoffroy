package org.formation.proxibanque.service;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;
import org.formation.proxibanque.dto.ClientUpdateDto;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.Conseiller;
import org.formation.proxibanque.exception.MetierException;
import org.formation.proxibanque.mapper.ClientMapper;
import org.formation.proxibanque.repository.ClientRepository;
import org.formation.proxibanque.repository.ConseillerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ConseillerRepository conseillerRepository;
    private final ClientMapper mapper;

    @Override
    @Transactional
    public ClientDto creerClient(ClientCreateDto dto) {
        if (!List.of("PARTICULIER", "ENTREPRISE").contains(dto.type())) {
            throw new IllegalArgumentException("Le type doit être PARTICULIER ou ENTREPRISE");
        }
        Conseiller conseiller = conseillerRepository.findById(dto.conseillerId())
                .orElseThrow(() -> new MetierException("Conseiller introuvable : " + dto.conseillerId()));
        Client client = mapper.toEntity(dto);
        conseiller.ajouterClient(client);
        Client saved = clientRepository.save(client);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClientDto> lireClient(Long id) {
        return clientRepository.findById(id).map(mapper::toDto);
    }

    @Override
    @Transactional
    public Optional<ClientDto> modifierClient(Long id, ClientUpdateDto dto) {
        return clientRepository.findById(id).map(existing -> {
            mapper.updateEntity(existing, dto);
            return mapper.toDto(existing);
        });
    }

    @Override
    @Transactional
    public boolean supprimerClient(Long id) {
        Client client = clientRepository.findById(id).orElse(null);
        if (client == null) {
            return false;
        }
        client.desactiverCartes();
        clientRepository.delete(client);
        return true;
    }
}
