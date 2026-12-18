package org.formation.proxibanque.service;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;
import org.formation.proxibanque.dto.ClientUpdateDto;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.Conseiller;
import org.formation.proxibanque.exception.IntrouvableException;
import org.formation.proxibanque.mapper.ClientMapper;
import org.formation.proxibanque.repository.ClientRepository;
import org.formation.proxibanque.repository.ConseillerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ConseillerRepository conseillerRepository;
    private final ClientMapper mapper;

    @Override
    @Transactional
    public ClientDto creerClient(ClientCreateDto dto) {
        Conseiller conseiller = conseillerRepository.findById(dto.conseillerId())
                .orElseThrow(() -> new IntrouvableException("Conseiller introuvable : " + dto.conseillerId()));
        Client client = mapper.toEntity(dto);
        conseiller.ajouterClient(client);
        return mapper.toDto(clientRepository.save(client));
    }

    @Override
    @Transactional(readOnly = true)
    public ClientDto lireClient(Long id) {
        return mapper.toDto(trouverClient(id));
    }

    @Override
    @Transactional
    public ClientDto modifierClient(Long id, ClientUpdateDto dto) {
        Client client = trouverClient(id);
        mapper.updateEntity(client, dto);
        return mapper.toDto(client);
    }

    @Override
    @Transactional
    public void supprimerClient(Long id) {
        Client client = trouverClient(id);
        client.desactiverCartes();
        clientRepository.delete(client);
    }

    private Client trouverClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new IntrouvableException("Client introuvable : " + id));
    }
}
