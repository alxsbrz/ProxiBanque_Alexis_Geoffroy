package org.formation.proxibanque.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class Client extends Personne {

    public static final double SEUIL_FORTUNE = 500000;

    private String adresse;
    private String codePostal;
    private String ville;
    private String telephone;
    private String type;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private CompteCourant compteCourant;
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private CompteEpargne compteEpargne;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "client_id")
    private List<Placement> placements = new ArrayList<>();

    public List<Compte> getComptes() {
        List<Compte> comptes = new ArrayList<>();
        if (compteCourant != null) {
            comptes.add(compteCourant);
        }
        if (compteEpargne != null) {
            comptes.add(compteEpargne);
        }
        return comptes;
    }

    public double getAvoirs() {
        double avoirs = 0;
        for (Compte compte : getComptes()) {
            avoirs += compte.getSolde();
        }
        return avoirs;
    }

    public boolean estFortune() {
        return getAvoirs() > SEUIL_FORTUNE;
    }

    public void ajouterPlacement(Placement placement) {
        placements.add(placement);
    }

    public void desactiverCartes() {
        for (Compte compte : getComptes()) {
            for (CarteBancaire carte : compte.getCartes()) {
                carte.desactiver();
            }
        }
    }
}
