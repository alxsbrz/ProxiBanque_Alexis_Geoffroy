package org.formation.proxibanque.entity;

import org.formation.proxibanque.exception.LimiteClientsException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConseillerTest {

    @Test
    void unConseillerPeutGererDixClients() {
        Conseiller conseiller = new Conseiller();

        for (int i = 0; i < 10; i++) {
            conseiller.ajouterClient(new Client());
        }

        assertThat(conseiller.getClients()).hasSize(10);
    }

    @Test
    void unConseillerNePeutPasGererOnzeClients() {
        Conseiller conseiller = new Conseiller();
        for (int i = 0; i < 10; i++) {
            conseiller.ajouterClient(new Client());
        }

        assertThatThrownBy(() -> conseiller.ajouterClient(new Client()))
                .isInstanceOf(LimiteClientsException.class);
        assertThat(conseiller.getClients()).hasSize(10);
    }
}
