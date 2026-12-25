# Rapport qualité — lot de Cédric

**Date de vérification : 25 décembre 2026**  
**Dépôt :** `sionetottayassersoufiane-prog/Faso-Tontine`  
**Branche :** `feature/cedric-qualite-tests`  
**Pull request :** #3

## 1. Vérifications exécutées

Le test personnel `tests/verification/VerificationsCedricTest.java` ajoute trois cas RG01 :

- un numéro de huit chiffres est accepté après suppression des espaces ;
- un numéro trop court est rejeté ;
- une valeur nulle est rejetée ;
- les entrées invalides exposent le code `RG01`.

Deux fichiers de tests du ZIP ont aussi été portés :

- `tests/ArchitectureTest.java` : 1 test sur l'indépendance du cœur métier ;
- `tests/CloisonnementAdaptateursTest.java` : 2 tests sur la séparation des adaptateurs entrants et sortants.

La CI GitHub Actions `Vérification Maven` a réussi sur le commit `f1522cdece0005121e2e89f3abb4a1ef932c3b69` (run 51796089364). Cette exécution a installé Java 17, démarré PostgreSQL 16, créé la base dédiée `fasotontine_test`, puis terminé `mvn --batch-mode --no-transfer-progress clean verify` avec succès.

La présence du service PostgreSQL dans la CI prépare les tests d'intégration, mais ne prouve pas que les tests d'intégration du ZIP ont été exécutés : leurs classes ne sont pas encore toutes dans cette branche.

## 2. Inventaire du dossier ZIP

Le comptage local des annotations `@Test` donne **53 occurrences** :

| Fichier | Tests |
|---|---:|
| `ArchitectureTest.java` | 1 |
| `CloisonnementAdaptateursTest.java` | 2 |
| `FasoVerifyTest.java` | 8 |
| `MenuUssdTest.java` | 6 |
| `NotificationsTest.java` | 7 |
| `PagesWebIT.java` | 5 |
| `ReglesDeGestionTest.java` | 23 |
| `ScenarioSongTaabaIT.java` | 1 |
| **Total** | **53** |

`Memoire.java` et `JeuSongTaaba.java` sont des classes d'assistance, pas des classes de tests.

À ce stade, les deux fichiers d'architecture/cloisonnement (3 tests) ont été portés. Les six autres classes de tests et les deux classes d'assistance restent à intégrer et à adapter si les API du dépôt ont évolué. Le total de 53 est un inventaire statique, pas un décompte d'exécution Maven.

## 3. Vérifications manuelles non réalisées

Les essais suivants nécessitent des équipements ou environnements que cette exécution distante ne fournit pas :

- installation sur une machine Windows neuve en suivant uniquement le guide ;
- exécution réelle de `lancer.bat` et `test.bat` sous Windows ;
- recette manuelle complète sur une base neuve ;
- photographie d'un QR code de reçu et lecture/import avec un vrai téléphone ;
- essais macOS et montée en charge.

Les scripts shell ont été rendus exécutables dans Git. Les scripts Windows ne sont pas déclarés testés.

## 4. Suite du travail

1. intégrer les six classes de tests restantes et les deux classes d'assistance du ZIP ;
2. exécuter les 53 tests, y compris les tests PostgreSQL d'intégration ;
3. relever les nombres réellement exécutés, réussis, échoués et ignorés depuis les rapports Maven ;
4. réaliser la recette manuelle Windows et QR avec un téléphone, puis actualiser ce rapport et le registre des anomalies ;
5. faire valider la PR avant toute fusion vers `main`.
