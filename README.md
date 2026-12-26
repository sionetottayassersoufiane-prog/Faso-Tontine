# FasoTontine — Groupe 3

Application de gestion d'une tontine rotative, conçue autour du scénario Song-Taaba.

- Dépôt : https://github.com/sionetottayassersoufiane-prog/Faso-Tontine
- Tableau de suivi : https://trello.com/b/jbwMaKao/faso-tontine
- Branche documentaire de Doriane : `docs/doriane-kanban-flux`

## Équipe et responsabilités déclarées

- SIONE Totta Yasser Soufiane : architecture et développement du domaine/persistance.
- AKPO Okaté Nandja : développement des adaptateurs applicatifs et notifications.
- KOARA Doriane : coordination Kanban, cadrage, documentation et secrétariat.
- KABORE Kiswendsida Cédric : qualité, essais et recette.

## Périmètre fonctionnel prévu

Le cadrage du groupe porte sur :
- F1 : tontines et membres ;
- F2 : cotisations et pénalités ;
- F3 : calendrier des tours et versements ;
- F4 : authentification et rôles ;
- F6 : notifications multicanal ;
- F10 : accès USSD simulé.

Les paiements et notifications externes sont prévus comme simulations. Le projet ne doit pas être présenté comme un service de paiement réel.

## Socle technique déclaré

Java 17, Maven, PostgreSQL et une architecture hexagonale. Le fichier `pom.xml` définit Java 17 et les dépendances du projet.

## État du dépôt vérifié le 26/12/2026

Le dépôt contient actuellement :
- le domaine (`src/domaine/modele`, `src/domaine/port`, `src/domaine/service`) ;
- des adaptateurs de sortie JDBC et techniques (`src/sortie`) ;
- l'assemblage partiel (`src/demarrage/Composition.java`, `Services.java`) ;
- le schéma PostgreSQL (`src/ressources/schema.sql`) ;
- les décisions d'architecture (`docs/decisions.md`).

**La livraison exécutable n'est pas encore vérifiable à partir de cet état du dépôt.** L'arborescence examinée ne contient pas `src/entree`, ni `src/demarrage/Main.java), ni le répertoire `tests/`. Or `pom.xml` déclare `demarrage.Main` comme classe principale et `tests` comme répertoire de tests ; `Composition.java` référence également des classes absentes de l'arborescence (`CanalSimule`, `ServiceAuthentification`, `ServiceNotifications`). Le lancement et les tests du produit complet ne peuvent donc pas être annoncés comme validés sur la seule base de ce dépôt.

## Construction et tests

Après réintégration des classes et tests manquants, les commandes prévues sont :

```bash
mvn clean test
mvn clean package
java -jar target/fasotontine.jar
```

Ces commandes sont des commandes cibles, pas une preuve de réussite actuelle. Le poste d'analyse utilisé pour la revue ne dispose pas de Maven.

## Documentation

- [Note de cadrage](docs/note-de-cadrage.md)
- [Cahier des charges](docs/cahier-des-charges.md)
- [Conception UML et maquettes](docs/conception/README.md)
- [État des livrables et vérifications](docs/rapport/etat-des-livrables.md)
- [Suivi Kanban](docs/kanban.md)
- [Décisions d'architecture](docs/decisions.md)

Les dates Kanban, les validations de l'encadrant, les résultats de tests et les comparaisons avec les groupes 4 et 5 ne sont renseignés que lorsqu'une preuve vérifiable est disponible.
