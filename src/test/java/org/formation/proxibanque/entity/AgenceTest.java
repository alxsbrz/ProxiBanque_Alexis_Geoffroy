package org.formation.proxibanque.entity;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class AgenceTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void numeroDeCinqCaracteresEstValide() {
        assertThat(validator.validate(new Agence("AG001", LocalDate.now()))).isEmpty();
    }

    @Test
    void numeroQuiNeFaitPasCinqCaracteresEstRefuse() {
        assertThat(validator.validate(new Agence("AG01", LocalDate.now()))).hasSize(1);
        assertThat(validator.validate(new Agence("AG0001", LocalDate.now()))).hasSize(1);
    }
}
