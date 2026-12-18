package org.formation.proxibanque.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.formation.proxibanque.exception.MetierException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@NoArgsConstructor
@Getter
@Setter
public abstract class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    @Setter(AccessLevel.NONE)
    private double solde;
    private LocalDate dateOuverture;

    @OneToMany
    @JoinColumn(name = "compte_id")
    private List<CarteBancaire> cartes = new ArrayList<>();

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
            throw new MetierException("Solde insuffisant sur le compte " + numero);
        }
        solde -= montant;
    }
}
