package org.formation.proxibanque.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class CompteEpargne extends Compte {

    private double taux = 0.03;

    public CompteEpargne(String numero, double solde) {
        super(numero, solde);
    }

    @Override
    public boolean peutDebiter(double montant) {
        return getSolde() - montant >= 0;
    }
}
