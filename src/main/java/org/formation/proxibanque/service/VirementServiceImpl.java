package org.formation.proxibanque.service;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.entity.Compte;
import org.formation.proxibanque.exception.IntrouvableException;
import org.formation.proxibanque.repository.CompteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VirementServiceImpl implements VirementService {

    private final CompteRepository repository;

    @Override
    @Transactional
    public void virement(Long sourceId, Long destinationId, double montant) {
        if (montant <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
        if (sourceId.equals(destinationId)) {
            throw new IllegalArgumentException("Les deux comptes doivent être différents");
        }
        Compte source = trouverCompte(sourceId);
        Compte destination = trouverCompte(destinationId);
        source.debiter(montant);
        destination.crediter(montant);
    }

    private Compte trouverCompte(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IntrouvableException("Compte introuvable : " + id));
    }
}
