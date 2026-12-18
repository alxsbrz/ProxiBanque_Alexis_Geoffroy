package org.formation.proxibanque.dto;

import java.time.LocalDate;

public record PlacementDto(Long id, String bourse, double montant, LocalDate date) { }
