package org.formation.proxibanque.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class CompteCourant extends Compte {

    private double decouvert = 1000;

    public CompteCourant(String numero, double solde) {
        super(numero, solde);
    }

    @Override
    public boolean peutDebiter(double montant) {
        return getSolde() - montant >= -decouvert;
    }
}
