package org.formation.proxibanque.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PlacementCreateDto(
        @NotNull(message = "Le compte est obligatoire")
        Long compteId,
        @NotNull(message = "La bourse est obligatoire")
        String bourse,
        @Positive(message = "Le montant doit être positif")
        double montant) { }
