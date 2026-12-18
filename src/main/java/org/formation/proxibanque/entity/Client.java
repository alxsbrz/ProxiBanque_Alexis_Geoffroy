package org.formation.proxibanque.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.Pattern;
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

    private String adresse;
    private String codePostal;
    private String ville;
    private String telephone;
    @Pattern(regexp = "PARTICULIER|ENTREPRISE", message = "Le type doit être PARTICULIER ou ENTREPRISE")
    private String type;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private CompteCourant compteCourant;
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private CompteEpargne compteEpargne;

    @OneToMany
    @JoinColumn(name = "client_id")
    private List<CarteBancaire> cartes = new ArrayList<>();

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
        return getComptes().stream().mapToDouble(Compte::getSolde).sum();
    }

    public void ajouterPlacement(Placement placement) {
        placements.add(placement);
    }

    public void desactiverCartes() {
        cartes.forEach(CarteBancaire::desactiver);
    }
}
