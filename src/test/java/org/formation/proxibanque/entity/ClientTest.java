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
    void desactiverCartesDesactiveLesCartesDeTousSesComptes() {
        CarteBancaire carteCourant = new CarteBancaire("4970", "VISA_ELECTRON");
        CarteBancaire carteEpargne = new CarteBancaire("4971", "VISA_PREMIER");
        Client client = new Client();
        client.setCompteCourant(new CompteCourant("CC1", 0));
        client.setCompteEpargne(new CompteEpargne("CE1", 0));
        client.getCompteCourant().getCartes().add(carteCourant);
        client.getCompteEpargne().getCartes().add(carteEpargne);

        assertThat(carteCourant.isActive()).isTrue();
        assertThat(carteEpargne.isActive()).isTrue();

        client.desactiverCartes();

        assertThat(carteCourant.isActive()).isFalse();
        assertThat(carteEpargne.isActive()).isFalse();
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

    @Test
    void unClientEstFortuneAuDelaDe500000() {
        Client client = new Client();
        client.setCompteCourant(new CompteCourant("CC1", 300000));
        CompteEpargne epargne = new CompteEpargne("CE1", 250000);
        client.setCompteEpargne(epargne);

        assertThat(client.estFortune()).isTrue();

        epargne.debiter(50000);

        assertThat(client.estFortune()).isFalse();
    }
}
