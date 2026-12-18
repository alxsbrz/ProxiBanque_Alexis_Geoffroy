package org.formation.proxibanque.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ClientTest {

    @Test
    void avoirsSontLaSommeDesSoldesDesComptes() {
        Client client = new Client();
        client.setCompteCourant(new CompteCourant("CC1", -200));
        client.setCompteEpargne(new CompteEpargne("CE1", 10000));

        assertThat(client.getComptes()).hasSize(2);
        assertThat(client.getAvoirs()).isEqualTo(9800);
    }

    @Test
    void avoirsSontNulsSansCompte() {
        Client client = new Client();

        assertThat(client.getComptes()).isEmpty();
        assertThat(client.getAvoirs()).isZero();
    }

    @Test
    void desactiverCartesDesactiveToutesLesCartes() {
        Client client = new Client();
        client.getCartes().add(new CarteBancaire("4970", "VISA_ELECTRON"));
        client.getCartes().add(new CarteBancaire("4971", "VISA_PREMIER"));

        assertThat(client.getCartes()).allMatch(CarteBancaire::isActive);

        client.desactiverCartes();

        assertThat(client.getCartes()).noneMatch(CarteBancaire::isActive);
    }

    @Test
    void ajouterPlacementRattacheLePlacementAuClient() {
        Client client = new Client();

        client.ajouterPlacement(new Placement("PARIS", 1000, LocalDate.now()));

        assertThat(client.getPlacements())
                .singleElement()
                .extracting(Placement::getBourse)
                .isEqualTo("PARIS");
    }
}
