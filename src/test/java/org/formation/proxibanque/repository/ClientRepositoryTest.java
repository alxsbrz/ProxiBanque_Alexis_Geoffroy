package org.formation.proxibanque.repository;

import org.formation.proxibanque.entity.CarteBancaire;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.CompteCourant;
import org.formation.proxibanque.entity.CompteEpargne;
import org.formation.proxibanque.entity.Placement;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.LocalDate;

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
    void supprimerUnClientSupprimeSesComptesEtPlacementsEtGardeSesCartes() {
        CarteBancaire carte = entityManager.persist(new CarteBancaire("4970999999999999", "VISA_PREMIER"));
        Client client = new Client();
        client.setNom("Test");
        client.setPrenom("Client");
        client.setType("PARTICULIER");
        client.setCompteCourant(new CompteCourant("CC9999", 100));
        client.setCompteEpargne(new CompteEpargne("CE9999", 200));
        client.getCartes().add(carte);
        client.ajouterPlacement(new Placement("PARIS", 1000, LocalDate.now()));
        entityManager.persist(client);
        entityManager.flush();
        Long clientId = client.getId();
        Long compteCourantId = client.getCompteCourant().getId();
        Long compteEpargneId = client.getCompteEpargne().getId();
        Long placementId = client.getPlacements().getFirst().getId();
        entityManager.clear();

        Client trouve = repository.findById(clientId).orElseThrow();
        trouve.desactiverCartes();
        repository.delete(trouve);
        entityManager.flush();
        entityManager.clear();

        assertThat(repository.findById(clientId)).isEmpty();
        assertThat(entityManager.find(CompteCourant.class, compteCourantId)).isNull();
        assertThat(entityManager.find(CompteEpargne.class, compteEpargneId)).isNull();
        assertThat(entityManager.find(Placement.class, placementId)).isNull();
        CarteBancaire carteRestante = entityManager.find(CarteBancaire.class, carte.getId());
        assertThat(carteRestante).isNotNull();
        assertThat(carteRestante.isActive()).isFalse();
    }

    @Test
    void unPlacementAjouteAuClientRecoitUnIdAuFlush() {
        Client fortune = repository.findAll().stream()
                .filter(client -> client.getAvoirs() > 500000)
                .findFirst()
                .orElseThrow();
        Placement placement = new Placement("NEW_YORK", 50000, LocalDate.now());

        fortune.ajouterPlacement(placement);
        repository.flush();

        assertThat(placement.getId()).isNotNull();
    }
}
