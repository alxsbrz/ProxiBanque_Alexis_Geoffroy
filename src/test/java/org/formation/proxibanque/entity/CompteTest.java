package org.formation.proxibanque.entity;

import org.formation.proxibanque.exception.SoldeInsuffisantException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CompteTest {

    @Test
    void compteCourantAUnDecouvertDe1000ParDefaut() {
        assertThat(new CompteCourant("CC1", 0).getDecouvert()).isEqualTo(1000);
    }

    @Test
    void compteEpargneAUnTauxDe3PourcentParDefaut() {
        assertThat(new CompteEpargne("CE1", 0).getTaux()).isEqualTo(0.03);
    }

    @Test
    void crediterAugmenteLeSolde() {
        CompteEpargne compte = new CompteEpargne("CE1", 100);

        compte.crediter(50);

        assertThat(compte.getSolde()).isEqualTo(150);
    }

    @Test
    void compteCourantPeutDescendreJusquAuDecouvert() {
        CompteCourant compte = new CompteCourant("CC1", 100);

        compte.debiter(1100);

        assertThat(compte.getSolde()).isEqualTo(-1000);
    }

    @Test
    void compteCourantRefuseUnDebitAuDelaDuDecouvert() {
        CompteCourant compte = new CompteCourant("CC1", 100);

        assertThatThrownBy(() -> compte.debiter(1101))
                .isInstanceOf(SoldeInsuffisantException.class);
        assertThat(compte.getSolde()).isEqualTo(100);
    }

    @Test
    void compteEpargnePeutDescendreJusquAZero() {
        CompteEpargne compte = new CompteEpargne("CE1", 500);

        compte.debiter(500);

        assertThat(compte.getSolde()).isZero();
    }

    @Test
    void compteEpargneNeDescendJamaisSousZero() {
        CompteEpargne compte = new CompteEpargne("CE1", 500);

        assertThatThrownBy(() -> compte.debiter(501))
                .isInstanceOf(SoldeInsuffisantException.class);
        assertThat(compte.getSolde()).isEqualTo(500);
    }
}
