package org.formation.proxibanque.dto;

public record ClientDto(
        Long id,
        String nom,
        String prenom,
        String adresse,
        String codePostal,
        String ville,
        String telephone,
        String type) { }
