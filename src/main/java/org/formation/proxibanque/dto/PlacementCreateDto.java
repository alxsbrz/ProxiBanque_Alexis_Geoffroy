package org.formation.proxibanque.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record PlacementCreateDto(
        @NotNull(message = "Le compte est obligatoire")
        Long compteId,
        @NotNull(message = "La bourse est obligatoire")
        @Pattern(regexp = "PARIS|NEW_YORK|TOKYO", message = "La bourse doit être PARIS, NEW_YORK ou TOKYO")
        String bourse,
        @Positive(message = "Le montant doit être positif")
        double montant) { }
