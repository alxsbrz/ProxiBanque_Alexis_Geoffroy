package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;
import org.formation.proxibanque.dto.ClientUpdateDto;
import org.formation.proxibanque.entity.CarteBancaire;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.CompteCourant;
import org.formation.proxibanque.entity.Conseiller;
import org.formation.proxibanque.exception.MetierException;
import org.formation.proxibanque.mapper.ClientMapper;
import org.formation.proxibanque.mapper.ClientMapperImpl;
import org.formation.proxibanque.repository.ClientRepository;
import org.formation.proxibanque.repository.ConseillerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private ConseillerRepository conseillerRepository;
    @Spy
    private ClientMapper mapper = new ClientMapperImpl();
    @InjectMocks
    private ClientServiceImpl service;

    private final ClientCreateDto nouveauClient = new ClientCreateDto(
            1L, "Dupont", "Jean", "12 rue des Lilas", "75011", "Paris", "0601020304", "PARTICULIER");

    @Test
    void creerClientLeRattacheAuConseiller() {
        Conseiller conseiller = new Conseiller();
        given(conseillerRepository.findById(1L)).willReturn(Optional.of(conseiller));
        given(clientRepository.save(any(Client.class))).willAnswer(invocation -> invocation.getArgument(0));

        ClientDto cree = service.creerClient(nouveauClient);

        assertThat(cree.nom()).isEqualTo("Dupont");
        assertThat(cree.type()).isEqualTo("PARTICULIER");
        assertThat(conseiller.getClients()).hasSize(1);
    }

    @Test
    void creerClientAvecUnTypeInconnuEchoue() {
        ClientCreateDto autre = new ClientCreateDto(1L, "Dupont", "Jean", null, null, null, null, "AUTRE");

        assertThatThrownBy(() -> service.creerClient(autre))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Le type doit être PARTICULIER ou ENTREPRISE");
        then(clientRepository).shouldHaveNoInteractions();
    }

    @Test
    void creerClientAvecConseillerIntrouvableEchoue() {
        given(conseillerRepository.findById(1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.creerClient(nouveauClient))
                .isInstanceOf(MetierException.class)
                .hasMessage("Conseiller introuvable : 1");
    }

    @Test
    void creerClientRefuseSiLeConseillerADejaDixClients() {
        Conseiller conseiller = new Conseiller();
        for (int i = 0; i < 10; i++) {
            conseiller.ajouterClient(new Client());
        }
        given(conseillerRepository.findById(1L)).willReturn(Optional.of(conseiller));

        assertThatThrownBy(() -> service.creerClient(nouveauClient))
                .isInstanceOf(MetierException.class);
        then(clientRepository).should(never()).save(any());
    }

    @Test
    void lireClientRetourneLeClient() {
        Client client = new Client();
        client.setId(3L);
        client.setNom("Lefebvre");
        given(clientRepository.findById(3L)).willReturn(Optional.of(client));

        Optional<ClientDto> lu = service.lireClient(3L);

        assertThat(lu).isPresent();
        assertThat(lu.get().id()).isEqualTo(3L);
        assertThat(lu.get().nom()).isEqualTo("Lefebvre");
    }

    @Test
    void lireClientIntrouvableRetourneVide() {
        given(clientRepository.findById(99L)).willReturn(Optional.empty());

        assertThat(service.lireClient(99L)).isEmpty();
    }

    @Test
    void modifierClientChangeSeulementLesCoordonnees() {
        Client client = new Client();
        client.setNom("Dupont");
        client.setAdresse("12 rue des Lilas");
        client.setVille("Paris");
        client.setTelephone("0601020304");
        given(clientRepository.findById(1L)).willReturn(Optional.of(client));

        ClientDto modifie = service.modifierClient(1L, new ClientUpdateDto("3 rue Neuve", "69001", "Lyon", null))
                .orElseThrow();

        assertThat(modifie.nom()).isEqualTo("Dupont");
        assertThat(modifie.adresse()).isEqualTo("3 rue Neuve");
        assertThat(modifie.codePostal()).isEqualTo("69001");
        assertThat(modifie.ville()).isEqualTo("Lyon");
        assertThat(modifie.telephone()).isEqualTo("0601020304");
    }

    @Test
    void modifierClientIntrouvableRetourneVide() {
        given(clientRepository.findById(99L)).willReturn(Optional.empty());

        assertThat(service.modifierClient(99L, new ClientUpdateDto(null, null, "Lyon", null))).isEmpty();
    }

    @Test
    void supprimerClientDesactiveSesCartesEtLeSupprime() {
        CarteBancaire carte = new CarteBancaire("4970", "VISA_ELECTRON");
        Client client = new Client();
        client.setCompteCourant(new CompteCourant("CC1", 0));
        client.getCompteCourant().getCartes().add(carte);
        given(clientRepository.findById(1L)).willReturn(Optional.of(client));

        boolean supprime = service.supprimerClient(1L);

        assertThat(supprime).isTrue();
        assertThat(carte.isActive()).isFalse();
        then(clientRepository).should().delete(client);
    }

    @Test
    void supprimerClientIntrouvableRetourneFaux() {
        given(clientRepository.findById(99L)).willReturn(Optional.empty());

        assertThat(service.supprimerClient(99L)).isFalse();
        then(clientRepository).should(never()).delete(any());
    }
}
