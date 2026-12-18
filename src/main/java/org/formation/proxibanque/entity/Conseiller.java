package org.formation.proxibanque.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.formation.proxibanque.exception.LimiteClientsException;

import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class Conseiller extends Personne {

    public static final int MAX_CLIENTS = 10;

    @OneToMany
    @JoinColumn(name = "conseiller_id")
    private List<Client> clients = new ArrayList<>();

    public void ajouterClient(Client client) {
        if (clients.size() >= MAX_CLIENTS) {
            throw new LimiteClientsException("Un conseiller ne peut pas gérer plus de " + MAX_CLIENTS + " clients");
        }
        clients.add(client);
    }
}
