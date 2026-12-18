package org.formation.proxibanque.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class Gerant extends Personne {

    @OneToMany
    @JoinColumn(name = "gerant_id")
    private List<Conseiller> conseillers = new ArrayList<>();
}
