package org.formation.proxibanque.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class Agence {

    @Id
    @Size(min = 5, max = 5, message = "Le numéro d'agence doit faire 5 caractères")
    private String numero;
    private LocalDate dateCreation;

    @OneToOne
    private Gerant gerant;

    public Agence(String numero, LocalDate dateCreation) {
        this.numero = numero;
        this.dateCreation = dateCreation;
    }
}
