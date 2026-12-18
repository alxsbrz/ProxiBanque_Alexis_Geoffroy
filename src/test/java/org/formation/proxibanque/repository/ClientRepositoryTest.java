package org.formation.proxibanque.repository;

import org.formation.proxibanque.entity.CarteBancaire;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.CompteCourant;
import org.formation.proxibanque.entity.CompteEpargne;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ClientRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private ClientRepository repository;

    @Test
    void lesDonneesDeDepartSontChargees() {
        assertThat(repository.findAll())
                .hasSize(4)
                .filteredOn(client -> client.getAvoirs() > 500000)
                .extracting(Client::getNom)
                .containsExactly("Lefebvre");
    }

    @Test
    void laCarteDeDupontEstSurSonCompteCourant() {
        Client dupont = repository.findById(1L).orElseThrow();

        assertThat(dupont.getCompteCourant().getCartes())
                .singleElement()
                .extracting(CarteBancaire::getNumero)
                .isEqualTo("4970100000000001");
        assertThat(dupont.getCompteEpargne().getCartes()).isEmpty();
    }

    @Test
    void supprimerUnClientSupprimeSesComptesEtGardeSaCarteDesactivee() {
        Client dupont = repository.findById(1L).orElseThrow();

        dupont.desactiverCartes();
        repository.delete(dupont);

        assertThat(repository.findAll()).hasSize(3);
        entityManager.clear();

        assertThat(entityManager.find(CompteCourant.class, 1L)).isNull();
        assertThat(entityManager.find(CompteEpargne.class, 2L)).isNull();
        CarteBancaire carte = entityManager.find(CarteBancaire.class, 1L);
        assertThat(carte).isNotNull();
        assertThat(carte.isActive()).isFalse();
    }
}
