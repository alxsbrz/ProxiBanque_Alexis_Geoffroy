package org.formation.proxibanque.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class CarteBancaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    @Pattern(regexp = "VISA_ELECTRON|VISA_PREMIER", message = "Le type doit être VISA_ELECTRON ou VISA_PREMIER")
    private String type;
    private boolean active = true;

    public CarteBancaire(String numero, String type) {
        this.numero = numero;
        this.type = type;
    }

    public void desactiver() {
        active = false;
    }
}
