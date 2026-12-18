package org.formation.proxibanque.dto;

public record ClientUpdateDto(
        String adresse,
        String codePostal,
        String ville,
        String telephone) { }
