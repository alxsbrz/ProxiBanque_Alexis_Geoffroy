package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.PlacementCreateDto;
import org.formation.proxibanque.dto.PlacementDto;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.CompteCourant;
import org.formation.proxibanque.entity.CompteEpargne;
import org.formation.proxibanque.entity.Placement;
import org.formation.proxibanque.exception.MetierException;
import org.formation.proxibanque.mapper.PlacementMapper;
import org.formation.proxibanque.mapper.PlacementMapperImpl;
import org.formation.proxibanque.repository.ClientRepository;
import org.formation.proxibanque.repository.PlacementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class PatrimoineServiceImplTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private PlacementRepository placementRepository;
    @Spy
    private PlacementMapper mapper = new PlacementMapperImpl();
    @InjectMocks
    private PatrimoineServiceImpl service;

    private Client client;
    private CompteCourant compteCourant;
    private CompteEpargne compteEpargne;

    @BeforeEach
    void creerClient() {
        compteCourant = new CompteCourant("CC1", 300000);
        compteCourant.setId(1L);
        compteEpargne = new CompteEpargne("CE1", 250000);
        compteEpargne.setId(2L);
        client = new Client();
        client.setCompteCourant(compteCourant);
        client.setCompteEpargne(compteEpargne);
    }

    @Test
    void placerDebiteLeCompteEtEnregistreLePlacement() {
        given(clientRepository.findById(5L)).willReturn(Optional.of(client));
        given(placementRepository.save(any(Placement.class))).willAnswer(invocation -> invocation.getArgument(0));

        PlacementDto placement = service.placer(5L, new PlacementCreateDto(2L, "TOKYO", 100000));

        assertThat(placement.bourse()).isEqualTo("TOKYO");
        assertThat(placement.montant()).isEqualTo(100000);
        assertThat(placement.date()).isEqualTo(LocalDate.now());
        assertThat(compteEpargne.getSolde()).isEqualTo(150000);
        assertThat(client.getPlacements()).hasSize(1);
        then(placementRepository).should().save(client.getPlacements().getFirst());
    }

    @Test
    void placerSurUneBourseInconnueEchoue() {
        assertThatThrownBy(() -> service.placer(5L, new PlacementCreateDto(2L, "LONDRES", 100000)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("La bourse doit être PARIS, NEW_YORK ou TOKYO");
        then(clientRepository).shouldHaveNoInteractions();
    }

    @Test
    void placerPourUnClientNonFortuneEchoue() {
        compteCourant.debiter(299000);
        given(clientRepository.findById(5L)).willReturn(Optional.of(client));

        assertThatThrownBy(() -> service.placer(5L, new PlacementCreateDto(1L, "PARIS", 500)))
                .isInstanceOf(MetierException.class)
                .hasMessage("Le client n'est pas fortuné");
        assertThat(compteCourant.getSolde()).isEqualTo(1000);
        assertThat(client.getPlacements()).isEmpty();
    }

    @Test
    void placerDepuisUnCompteQuiNAppartientPasAuClientEchoue() {
        given(clientRepository.findById(5L)).willReturn(Optional.of(client));

        assertThatThrownBy(() -> service.placer(5L, new PlacementCreateDto(42L, "PARIS", 500)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(client.getPlacements()).isEmpty();
    }

    @Test
    void placerAvecSoldeInsuffisantNeDebiteRien() {
        given(clientRepository.findById(5L)).willReturn(Optional.of(client));

        assertThatThrownBy(() -> service.placer(5L, new PlacementCreateDto(2L, "NEW_YORK", 300000)))
                .isInstanceOf(MetierException.class);
        assertThat(compteEpargne.getSolde()).isEqualTo(250000);
        assertThat(client.getPlacements()).isEmpty();
        then(placementRepository).should(never()).save(any());
    }

    @Test
    void placerPourUnClientIntrouvableEchoue() {
        given(clientRepository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.placer(99L, new PlacementCreateDto(1L, "PARIS", 500)))
                .isInstanceOf(MetierException.class)
                .hasMessage("Client introuvable : 99");
    }
}
