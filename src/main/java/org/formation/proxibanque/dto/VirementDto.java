package org.formation.proxibanque.dto;

import jakarta.validation.constraints.NotNull;

public record VirementDto(
        @NotNull(message = "Le compte source est obligatoire")
        Long sourceId,
        @NotNull(message = "Le compte destination est obligatoire")
        Long destinationId,
        double montant) { }
