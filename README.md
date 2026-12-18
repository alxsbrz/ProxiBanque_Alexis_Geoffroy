# ProxiBanque

Projet Java / Spring Boot fait à deux, Alexis et Geoffroy, pour le module APPING2.

## Le contexte en deux minutes

ProxiBanque, c'est une banque « proche de ses clients », organisée en agences. Chaque agence a un gérant, le gérant a des conseillers, et chaque conseiller s'occupe d'au plus 10 clients. Un client peut avoir un compte courant et un compte épargne, et des cartes bancaires (Visa Electron ou Visa Premier).

Le sujet demande de modéliser en UML puis de coder ProxiBanqueSI, le système d'information de la banque. Avec, le conseiller doit pouvoir :

- créer, lire, modifier et supprimer un client ;
- faire des virements de compte à compte ;
- faire de la gestion de patrimoine (placements en bourse à Paris, New York ou Tokyo) pour les clients qui ont plus de 500 000 € ;
- plus tard : simuler des crédits et auditer une agence.

Le sujet insiste sur deux choses pour les premiers lots : le virement et la gestion de patrimoine. C'est ce qu'on a fait, avec la gestion des clients autour. La simulation de crédit et l'audit, c'est pour la suite.

Concrètement, c'est une API REST : pas d'interface graphique, on l'utilise avec des commandes `curl` (ou Postman), et elle répond en JSON. Exactement comme le projet coffeeMachine qu'on a fait en cours.

## Ce qu'on a fait, et pourquoi

On a commencé par le sujet et l'UML, avant d'écrire la moindre ligne de code. D'abord les cas d'utilisation, pour voir ce que le conseiller fait vraiment, puis le diagramme de classes. On l'a d'abord dessiné sur Visual Paradigm, mais la sauvegarde a lâché (session expirée en plein milieu), donc on l'a refait en PlantUML pour l'avoir direct dans le dépôt, à côté du code.

Ensuite, il fallait choisir l'architecture : en couches ou hexagonale. On a pris les couches. En vrai, l'hexagonal c'est bien quand on veut pouvoir changer de base ou d'interface sans toucher au métier, mais là on a une seule base et une seule API. Ça faisait juste deux fois plus de classes (ports, adaptateurs, deux modèles) pour le même résultat. Et surtout, c'est ce qu'on a vu en cours avec coffeeMachine, donc on sait l'expliquer.

Du coup on a vraiment calqué coffeeMachine : même découpage controller / service / repository / entity / dto / mapper, MapStruct pour convertir, Lombok, un `ControllerExceptionHandler`, le service qui renvoie un `Optional` et le contrôleur qui répond 404 quand ça n'existe pas, 422 quand le JSON envoyé n'est pas bon. Pareil pour les tests : MockMvc pour les contrôleurs, `@DataJpaTest` pour le repository, et on a ajouté des tests de service avec Mockito et des tests sur les entités.

Le gros changement en cours de route, c'est la carte bancaire. Au début on l'avait mise sur le client, parce que le sujet parle des « cartes du client ». Sauf qu'en codant la suppression d'un client, on s'est rendu compte que c'était pas logique : une carte, ça débite un compte, pas une personne. Donc on l'a déplacée sur le compte (voir les deux diagrammes plus bas).

Pour les types qui n'ont que quelques valeurs possibles (type de client, type de carte, bourse), on a hésité entre des enum et des String. On est restés sur des String pour coller au diagramme. Au début on vérifiait ça avec des regex, mais franchement c'était pas lisible, donc on a mis une simple liste de valeurs autorisées dans le service.

Geoffroy a aussi proposé une version tout en anglais, avec des `BigDecimal` et un format d'erreur plus poussé. On a préféré rester en français et proche du cours, mais on a repris deux idées : la règle « client fortuné » est maintenant dans la classe `Client` (`estFortune()`) au lieu d'être dans le service, et il n'y a plus de `setSolde` : un solde ne bouge que par `debiter` et `crediter`.

Au final : 60 tests, autour de 96 % des lignes couvertes (JaCoCo), et pas de fonctionnalité en plus de ce que demande le sujet.

## Lancer le projet

Il faut Java 25. Depuis la racine :

```
./mvnw spring-boot:run
```

L'API tourne sur `http://localhost:8080`. La base est une H2 en mémoire, remplie au démarrage par `src/main/resources/import.sql`. Elle repart de zéro à chaque relance, donc si on veut refaire les tests depuis le début, on relance l'appli.

Les tests et la couverture :

```
./mvnw test
```

Le rapport JaCoCo est ensuite dans `target/site/jacoco/index.html`.

Pour regarder la base pendant que ça tourne : `http://localhost:8080/h2-console`, URL JDBC `jdbc:h2:mem:proxibanque`, utilisateur `sa`, pas de mot de passe. Par exemple `SELECT * FROM compte;`.

## L'UML

### Avant : la carte bancaire rattachée au client

![Diagramme de classes, première version](uml/03a-classes-entites-avant.png)

### Après : la carte bancaire rattachée au compte

![Diagramme de classes, version finale](uml/03b-classes-entites-apres.png)

La différence est en bas à gauche : la carte est maintenant reliée à `Compte`, et `Client` a gagné `estFortune()`. Le reste n'a pas bougé.

Les autres diagrammes sont dans `uml/` : les cas d'utilisation (`01`) et les couches de l'application (`02`).

## Comment c'est organisé

```
controller  ->  service  ->  repository  ->  base H2
                   |
                 entity
```

- `controller` : reçoit les requêtes HTTP et renvoie du JSON ;
- `service` : les règles de la banque, une interface et son implémentation (comme `CoffeeService` / `CoffeeServiceImpl`) ;
- `repository` : des interfaces qui étendent `JpaRepository`, Spring écrit le reste ;
- `entity` : les classes du diagramme, avec les annotations JPA ;
- `dto` et `mapper` : ce qu'on reçoit et ce qu'on renvoie, MapStruct fait la conversion ;
- `exception` : `MetierException`, levée quand une règle de la banque n'est pas respectée ;
- `ControllerExceptionHandler` : transforme les erreurs en réponses HTTP.

## Les règles qu'on a codées

- un conseiller a au plus 10 clients (`Conseiller.ajouterClient`) ;
- un compte courant peut descendre jusqu'à -1000 € de découvert, un compte épargne jamais sous 0 (`peutDebiter`, différent dans chaque type de compte) ;
- un virement débite et crédite dans la même transaction (`@Transactional`) : si ça plante au milieu, aucun solde ne bouge ;
- un client est fortuné quand la somme de ses soldes dépasse 500 000 € (`Client.estFortune`) ;
- on ne place que sur Paris, New York et Tokyo, et le montant est débité d'un compte du client ;
- quand on supprime un client, ses comptes et ses placements partent avec lui, et ses cartes sont désactivées mais restent en base.

## L'API

| Route | Ce que ça fait | Codes possibles |
|---|---|---|
| `POST /clients` | crée un client rattaché à un conseiller | 201, 422, 400 |
| `GET /clients/{id}` | lit un client | 200, 404 |
| `PATCH /clients/{id}` | modifie adresse, code postal, ville, téléphone | 200, 404 |
| `DELETE /clients/{id}` | supprime un client | 204, 404 |
| `POST /virements` | virement d'un compte vers un autre | 200, 422, 400 |
| `POST /clients/{id}/placements` | placement en bourse pour un client fortuné | 201, 422, 400 |

422 : le JSON envoyé n'est pas bon (un champ obligatoire qui manque, par exemple). 400 : une règle de la banque n'est pas respectée (montant négatif, solde insuffisant, conseiller déjà à 10 clients, client pas fortuné...).

## Les données de départ

| Client (id) | Conseiller | Comptes (id) |
|---|---|---|
| Dupont (1) | Durand | courant 1 : 1 500 €, épargne 2 : 8 000 € |
| Bernard (2) | Durand | courant 3 : 300 € |
| Lefebvre (3), le client fortuné | Petit | courant 4 : 250 000 €, épargne 5 : 400 000 € |
| Moreau (4), une entreprise | Petit | courant 6 : 12 000 € |

## 10 commandes pour tester

À lancer dans l'ordre, juste après avoir démarré l'appli. Le code HTTP s'affiche entre crochets à la fin.

1. Lire un client, attendu `[200]` :
```
curl -s -w ' [%{http_code}]\n' localhost:8080/clients/1
```

2. Un client qui n'existe pas, attendu `[404]` :
```
curl -s -w ' [%{http_code}]\n' localhost:8080/clients/99
```

3. Créer un client, attendu `[201]` :
```
curl -s -w ' [%{http_code}]\n' -X POST localhost:8080/clients -H 'Content-Type: application/json' -d '{"conseillerId":1,"nom":"Leroy","prenom":"Emma","adresse":"1 rue de la Paix","codePostal":"75002","ville":"Paris","telephone":"0600000000","type":"PARTICULIER"}'
```

4. Modifier juste la ville, attendu `[200]` :
```
curl -s -w ' [%{http_code}]\n' -X PATCH localhost:8080/clients/1 -H 'Content-Type: application/json' -d '{"ville":"Marseille"}'
```

5. Un virement normal de 500 €, attendu `[200]` :
```
curl -s -w ' [%{http_code}]\n' -X POST localhost:8080/virements -H 'Content-Type: application/json' -d '{"sourceId":1,"destinationId":2,"montant":500}'
```

6. Bernard dépasse son découvert (300 - 2 000), attendu `[400]` :
```
curl -s -w ' [%{http_code}]\n' -X POST localhost:8080/virements -H 'Content-Type: application/json' -d '{"sourceId":3,"destinationId":1,"montant":2000}'
```

7. Un virement sans compte source, attendu `[422]` :
```
curl -s -w ' [%{http_code}]\n' -X POST localhost:8080/virements -H 'Content-Type: application/json' -d '{"destinationId":2,"montant":50}'
```

8. Lefebvre, le client fortuné, place 10 000 € à Tokyo, attendu `[201]` :
```
curl -s -w ' [%{http_code}]\n' -X POST localhost:8080/clients/3/placements -H 'Content-Type: application/json' -d '{"compteId":5,"bourse":"TOKYO","montant":10000}'
```

9. Dupont n'est pas fortuné, attendu `[400]` :
```
curl -s -w ' [%{http_code}]\n' -X POST localhost:8080/clients/1/placements -H 'Content-Type: application/json' -d '{"compteId":1,"bourse":"PARIS","montant":100}'
```

10. Supprimer Dupont, attendu `[204]` (ensuite, dans la console H2, sa carte est toujours là avec `ACTIVE = FALSE`) :
```
curl -s -w ' [%{http_code}]\n' -X DELETE localhost:8080/clients/1
```

## Ce qui nous a posé problème

**La carte bancaire.** Comme dit plus haut, on l'a déplacée du client vers le compte. Du coup c'est une agrégation et pas une composition : quand on supprime le client, ses comptes partent, mais les cartes restent en base, désactivées, comme le demande le sujet. Hibernate met juste le lien vers le compte à null avant de supprimer le compte.

**L'héritage des comptes.** On avait commencé avec `SINGLE_TABLE` (une seule table `compte` avec une colonne `dtype`), mais H2 nous mettait des erreurs sur cette colonne dans les tests. On est passés en `JOINED` : une table `compte` pour ce qui est commun, puis `compte_courant` et `compte_epargne`. Par contre, dans `import.sql`, il faut insérer le compte d'abord, puis la ligne courant ou épargne avec le même id.

**Les transactions.** On a mis un moment à comprendre pourquoi `MetierException` devait hériter de `RuntimeException` : par défaut, Spring n'annule une transaction que sur ce type d'exception. Sinon, un virement refusé au milieu aurait pu laisser un débit sans le crédit.

**MapStruct.** Le mapper est en `ReportingPolicy.ERROR` comme dans le cours, donc il refuse de compiler si un champ n'est pas mappé. Il a fallu lister à la main les champs à ignorer (l'id, les comptes, les placements...).

**Le diagramme.** Visual Paradigm Online nous a lâchés à la sauvegarde, donc on est passés sur PlantUML. Au final c'est mieux : les diagrammes sont versionnés avec le code.

## Ce qu'il reste à faire

- la simulation de crédit (consommation et immobilier) ;
- l'audit d'une agence : vérifier qu'aucun compte particulier n'est à plus de 5 000 € de découvert, et aucun compte entreprise à plus de 50 000 €.
