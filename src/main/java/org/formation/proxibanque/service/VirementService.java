package org.formation.proxibanque.service;

public interface VirementService {

    void virement(Long sourceId, Long destinationId, double montant);
}
