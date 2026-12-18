package org.formation.proxibanque.service;

import org.formation.proxibanque.entity.CompteCourant;
import org.formation.proxibanque.entity.CompteEpargne;
import org.formation.proxibanque.exception.IntrouvableException;
import org.formation.proxibanque.exception.SoldeInsuffisantException;
import org.formation.proxibanque.repository.CompteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class VirementServiceImplTest {

    @Mock
    private CompteRepository repository;
    @InjectMocks
    private VirementServiceImpl service;

    @Test
    void virementDebiteLaSourceEtCrediteLaDestination() {
        CompteCourant source = new CompteCourant("CC1", 500);
        CompteEpargne destination = new CompteEpargne("CE1", 100);
        given(repository.findById(1L)).willReturn(Optional.of(source));
        given(repository.findById(2L)).willReturn(Optional.of(destination));

        service.virement(1L, 2L, 200);

        assertThat(source.getSolde()).isEqualTo(300);
        assertThat(destination.getSolde()).isEqualTo(300);
    }

    @Test
    void virementDepuisUnCompteCourantPeutUtiliserLeDecouvert() {
        CompteCourant source = new CompteCourant("CC1", 0);
        CompteEpargne destination = new CompteEpargne("CE1", 0);
        given(repository.findById(1L)).willReturn(Optional.of(source));
        given(repository.findById(2L)).willReturn(Optional.of(destination));

        service.virement(1L, 2L, 1000);

        assertThat(source.getSolde()).isEqualTo(-1000);
        assertThat(destination.getSolde()).isEqualTo(1000);
    }

    @Test
    void virementAvecSoldeInsuffisantNeDebiteRien() {
        CompteEpargne source = new CompteEpargne("CE1", 100);
        CompteCourant destination = new CompteCourant("CC1", 0);
        given(repository.findById(1L)).willReturn(Optional.of(source));
        given(repository.findById(2L)).willReturn(Optional.of(destination));

        assertThatThrownBy(() -> service.virement(1L, 2L, 200))
                .isInstanceOf(SoldeInsuffisantException.class);
        assertThat(source.getSolde()).isEqualTo(100);
        assertThat(destination.getSolde()).isZero();
    }

    @Test
    void virementAvecMontantNulOuNegatifEchoue() {
        assertThatThrownBy(() -> service.virement(1L, 2L, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.virement(1L, 2L, -50))
                .isInstanceOf(IllegalArgumentException.class);
        then(repository).shouldHaveNoInteractions();
    }

    @Test
    void virementVersLeMemeCompteEchoue() {
        assertThatThrownBy(() -> service.virement(1L, 1L, 100))
                .isInstanceOf(IllegalArgumentException.class);
        then(repository).shouldHaveNoInteractions();
    }

    @Test
    void virementAvecCompteIntrouvableEchoue() {
        given(repository.findById(1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.virement(1L, 2L, 100))
                .isInstanceOf(IntrouvableException.class);
    }
}
