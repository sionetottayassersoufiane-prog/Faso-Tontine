# Rapport qualité — lot de Cédric

**Date de vérification : 25 décembre 2026**  
**Dépôt :** `sionetottayassersoufiane-prog/Faso-Tontine`  
**Branche :** `feature/cedric-qualite-tests`  
**Pull request :** #3

## 1. Vérification exécutée

Le test personnel `tests/verification/VerificationsCedricTest.java` ajoute trois cas de test pour RG01 :

- un numéro de huit chiffres est accepté après suppression des espaces ;
- un numéro trop court est rejeté ;
- une valeur nulle est rejetée ;
- les entrées invalides exposent le code de règle `RG01`.

Le workflow GitHub Actions `Vérification Maven` s'est terminé avec le résultat **success** sur le commit du test personnel (run 51790635450), puis sur le commit qui ajoute ce rapport (run 51790765296). La compilation et la commande Maven `clean verify` ont donc réussi pour le contenu de la branche à ces deux révisions.

## 2. Inventaire exact du dossier de tests fourni

Le comptage local des annotations `@Test` donne **53 occurrences**, et non 52 :

| Fichier | Annotations `@Test` |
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

Ce total est un **comptage statique**, pas une preuve que les 53 tests ont été découverts et exécutés par Maven. Les fichiers de tests du ZIP ne sont pas encore tous intégrés dans cette branche. Le résultat CI réussi de cette PR ne doit donc pas être présenté comme une validation des 53 tests du ZIP.

## 3. Vérifications manuelles non réalisées

Les essais suivants restent à effectuer sur des environnements physiques adaptés :

- installation sur une machine Windows neuve en suivant uniquement le guide ;
- exécution de `lancer.bat` et `test.bat` sous Windows ;
- démarrage de PostgreSQL avec Docker et exécution des tests d'intégration ;
- recette manuelle sur une base neuve ;
- photographie d'un QR code de reçu avec un vrai téléphone et import du reçu.

Aucun résultat positif ou négatif n'est attribué à ces essais tant qu'ils n'ont pas été exécutés.

## 4. Suite du travail

1. porter les classes de tests du ZIP vers la version actuelle du dépôt et résoudre les éventuelles différences d'API ;
2. exécuter la suite complète avec PostgreSQL pour inclure les tests d'intégration ;
3. relever le nombre réellement exécuté, réussi, échoué ou ignoré dans les rapports Maven ;
4. mettre à jour le rapport final et la liste des anomalies après les essais disponibles ;
5. faire valider puis intégrer les lots dans `main`.
