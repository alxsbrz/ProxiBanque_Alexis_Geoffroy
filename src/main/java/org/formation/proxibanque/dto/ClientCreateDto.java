package org.formation.proxibanque.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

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
        String type) { }
