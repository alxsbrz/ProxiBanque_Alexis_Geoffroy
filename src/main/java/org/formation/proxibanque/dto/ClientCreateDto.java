package org.formation.proxibanque.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ClientCreateDto(
        @NotNull(message = "Le conseiller est obligatoire")
        Long conseillerId,
        @NotBlank(message = "Le nom est obligatoire")
        String nom,
        @NotBlank(message = "Le prénom est obligatoire")
        String prenom,
        String adresse,
        String codePostal,
        String ville,
        String telephone,
        @NotNull(message = "Le type est obligatoire")
        @Pattern(regexp = "PARTICULIER|ENTREPRISE", message = "Le type doit être PARTICULIER ou ENTREPRISE")
        String type) { }
