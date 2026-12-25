# Rapport qualité — lot de Cédric

**Date de vérification : 25 décembre 2026**  
**Dépôt :** `sionetottayassersoufiane-prog/Faso-Tontine`  
**Branche :** `feature/cedric-qualite-tests`  
**Pull request :** #3

## 1. Vérification exécutée

Le test personnel `tests/verification/VerificationsCedricTest.java` a été ajouté. Il vérifie :

- RG01 : un numéro de huit chiffres est accepté après suppression des espaces ;
- RG01 : un numéro trop court est rejeté ;
- RG01 : une valeur nulle est rejetée ;
- les deux cas invalides exposent le code de règle `RG01`.

La vérification automatisée GitHub Actions `Vérification Maven` s'est terminée avec le résultat **success** sur le commit `9bb16bb089045410abe41083ae6d327e460951b0` (run 51790635450). Cela confirme que `mvn clean verify` passe pour le contenu présent dans cette branche à cette date.

## 2. Écart détecté dans le dossier ZIP

Le rapport fourni annonce **53 tests**. Le comptage statique des annotations `@Test` dans les fichiers Java du dossier ZIP donne **52 occurrences** (dont 22 dans `ReglesDeGestionTest.java`, et non 23). Ce comptage statique n'est pas un résultat d'exécution Maven : il faut lancer la suite complète pour déterminer le nombre exact de tests réellement découverts par JUnit.

Les fichiers de tests du ZIP ne sont pas encore intégrés à cette branche. Le résultat CI ci-dessus ne doit donc pas être présenté comme une validation des 53 tests annoncés.

## 3. Vérifications manuelles non réalisées

Les essais suivants restent à effectuer sur un poste adapté :

- installation sur une machine Windows neuve en suivant uniquement le guide ;
- exécution de `lancer.bat` et `test.bat` ;
- démarrage de l'environnement Docker et tests avec PostgreSQL ;
- recette manuelle sur une base neuve ;
- photographie d'un QR code de reçu avec un vrai téléphone et import du reçu.

Aucun résultat positif ou négatif n'est attribué à ces essais tant qu'ils n'ont pas été exécutés.

## 4. Suite du travail

1. intégrer progressivement les tests du ZIP sur la base applicative complète ;
2. exécuter `mvn --batch-mode --no-transfer-progress clean verify` et corriger les incompatibilités ;
3. réconcilier le nombre réel de tests avec le rapport initial ;
4. mettre à jour le rapport final et la liste des anomalies après les essais disponibles ;
5. faire valider puis intégrer les lots dans `main`.

