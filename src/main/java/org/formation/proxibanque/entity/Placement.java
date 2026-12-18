package org.formation.proxibanque.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class Placement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Pattern(regexp = "PARIS|NEW_YORK|TOKYO", message = "La bourse doit être PARIS, NEW_YORK ou TOKYO")
    private String bourse;
    private double montant;
    private LocalDate date;

    public Placement(String bourse, double montant, LocalDate date) {
        this.bourse = bourse;
        this.montant = montant;
        this.date = date;
    }
}
