package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.PlacementCreateDto;
import org.formation.proxibanque.dto.PlacementDto;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.CompteCourant;
import org.formation.proxibanque.entity.CompteEpargne;
import org.formation.proxibanque.exception.ClientNonFortuneException;
import org.formation.proxibanque.exception.IntrouvableException;
import org.formation.proxibanque.exception.SoldeInsuffisantException;
import org.formation.proxibanque.mapper.PlacementMapper;
import org.formation.proxibanque.mapper.PlacementMapperImpl;
import org.formation.proxibanque.repository.ClientRepository;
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
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class PatrimoineServiceImplTest {

    @Mock
    private ClientRepository repository;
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
    void unClientEstFortuneAuDelaDe500000() {
        assertThat(service.estFortune(client)).isTrue();

        compteEpargne.setSolde(200000);

        assertThat(service.estFortune(client)).isFalse();
    }

    @Test
    void placerDebiteLeCompteEtAjouteLePlacement() {
        given(repository.findById(5L)).willReturn(Optional.of(client));

        PlacementDto placement = service.placer(5L, new PlacementCreateDto(2L, "TOKYO", 100000));

        assertThat(placement.bourse()).isEqualTo("TOKYO");
        assertThat(placement.montant()).isEqualTo(100000);
        assertThat(placement.date()).isEqualTo(LocalDate.now());
        assertThat(compteEpargne.getSolde()).isEqualTo(150000);
        assertThat(client.getPlacements()).hasSize(1);
        then(repository).should().flush();
    }

    @Test
    void placerPourUnClientNonFortuneEchoue() {
        compteCourant.setSolde(1000);
        given(repository.findById(5L)).willReturn(Optional.of(client));

        assertThatThrownBy(() -> service.placer(5L, new PlacementCreateDto(1L, "PARIS", 500)))
                .isInstanceOf(ClientNonFortuneException.class);
        assertThat(compteCourant.getSolde()).isEqualTo(1000);
        assertThat(client.getPlacements()).isEmpty();
    }

    @Test
    void placerDepuisUnCompteQuiNAppartientPasAuClientEchoue() {
        given(repository.findById(5L)).willReturn(Optional.of(client));

        assertThatThrownBy(() -> service.placer(5L, new PlacementCreateDto(42L, "PARIS", 500)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(client.getPlacements()).isEmpty();
    }

    @Test
    void placerAvecSoldeInsuffisantNeDebiteRien() {
        given(repository.findById(5L)).willReturn(Optional.of(client));

        assertThatThrownBy(() -> service.placer(5L, new PlacementCreateDto(2L, "NEW_YORK", 300000)))
                .isInstanceOf(SoldeInsuffisantException.class);
        assertThat(compteEpargne.getSolde()).isEqualTo(250000);
        assertThat(client.getPlacements()).isEmpty();
    }

    @Test
    void placerPourUnClientIntrouvableEchoue() {
        given(repository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.placer(99L, new PlacementCreateDto(1L, "PARIS", 500)))
                .isInstanceOf(IntrouvableException.class);
    }
}
