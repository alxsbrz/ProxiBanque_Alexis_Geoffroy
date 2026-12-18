package org.formation.proxibanque.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.formation.proxibanque.exception.SoldeInsuffisantException;
import org.hibernate.annotations.DiscriminatorOptions;

import java.time.LocalDate;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorOptions(force = true)
@NoArgsConstructor
@Getter
@Setter
public abstract class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    private double solde;
    private LocalDate dateOuverture;

    protected Compte(String numero, double solde) {
        this.numero = numero;
        this.solde = solde;
        this.dateOuverture = LocalDate.now();
    }

    public abstract boolean peutDebiter(double montant);

    public void crediter(double montant) {
        solde += montant;
    }

    public void debiter(double montant) {
        if (!peutDebiter(montant)) {
            throw new SoldeInsuffisantException("Solde insuffisant sur le compte " + numero);
        }
        solde -= montant;
    }
}
