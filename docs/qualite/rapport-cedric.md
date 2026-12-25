# Rapport qualité — contribution de Cédric

**Date de mise à jour : 25 décembre 2026**  
**Dépôt :** `sionetottayassersoufiane-prog/Faso-Tontine`  
**Branche :** `feature/cedric-qualite-tests`  
**Pull request :** #3

## 1. Périmètre et fichiers intégrés

Le dossier personnel a été relu : instructions, guide d'installation, rapport de tests, inventaire `jdeps`, scripts et dix fichiers Java. Les classes de tests et les deux classes d'assistance du ZIP sont présentes dans le dépôt :

- `ArchitectureTest.java`, `CloisonnementAdaptateursTest.java` ;
- `ReglesDeGestionTest.java`, `Memoire.java`, `JeuSongTaaba.java` ;
- `NotificationsTest.java`, `MenuUssdTest.java`, `FasoVerifyTest.java` ;
- `PagesWebIT.java`, `ScenarioSongTaabaIT.java`.

Les scripts `test.bat` et `test.sh`, le guide Markdown, le registre des anomalies, l'inventaire des dépendances, les sources LaTeX autonomes du guide et du rapport et le présent rapport sont également publiés. Les sources LaTeX ont été compilées avec pdfLaTeX ; les sources initiales du ZIP dépendaient de `preambule.tex` et `equipe.tex`, absents de l'archive. Le README renvoie vers ces livrables.

## 2. Comptage des tests du dossier personnel

Le comptage exact des annotations `@Test` dans les huit classes du ZIP donne **53** :

| Classe | Annotations `@Test` |
|---|---:|
| `ArchitectureTest` | 1 |
| `CloisonnementAdaptateursTest` | 2 |
| `FasoVerifyTest` | 8 à l'origine |
| `MenuUssdTest` | 6 |
| `NotificationsTest` | 7 |
| `PagesWebIT` | 5 |
| `ReglesDeGestionTest` | 23 |
| `ScenarioSongTaabaIT` | 1 |
| **Total du ZIP** | **53** |

L'écart antérieur de 52 provenait d'un comptage erroné de **22 au lieu de 23** annotations dans `ReglesDeGestionTest.java`. La 23e méthode est `unMembreNeVoitPasLesNumerosDesAutres`. `Memoire.java` et `JeuSongTaaba.java` sont des aides de test, sans annotation `@Test`.

Un test QR autonome supplémentaire a été ajouté à `FasoVerifyTest` pour tester le décodage indépendamment du rendu PDF. La suite issue du ZIP compte donc 54 tests après cet ajout. Trois tests personnels RG01 et 25 tests déjà présents sur la branche complètent le total de 82 tests exécutés par Maven.

## 3. Résultats Maven réellement obtenus

La dernière exécution complète vérifiée avant les mises à jour documentaires de ce commit est le run GitHub Actions **51847480535**, sur le commit `e16abb97f582e71c8c0d9cf266ac694dfab05ddd`. Les deux jobs Linux et Windows sont terminés avec **success** :

| Suite | Exécutés | Réussis | Ignorés |
|---|---:|---:|---:|
| Règles RG01 à RG11 et cas associés | 23 | 23 | 0 |
| Tests personnels RG01 de Cédric | 3 | 3 | 0 |
| Notifications F6 | 7 | 7 | 0 |
| Menu USSD F10 | 6 | 6 | 0 |
| Reçus et QR FasoVerify | 9 | 8 | 1 |
| Architecture et cloisonnement | 3 | 3 | 0 |
| Scénario Song-Taaba PostgreSQL | 1 | 1 | 0 |
| Pages Web | 5 | 4 | 1 |
| Tests déjà présents sur la branche : authentification/autorisations, sécurité HTML et service de notifications | 25 | 25 | 0 |
| **Total Maven (Surefire + Failsafe)** | **82** | **80** | **2** |

**Bilan : 80 réussites, 2 tests ignorés explicitement, 0 échec, 0 erreur.** Les deux tests ignorés sont `FasoVerifyTest.lePdfEstUnA5DontLeQrSeRelit` et `PagesWebIT.unRecuSeTelechargeEtSeVerifieParImage`. Ils ne sont pas comptés comme réussis.

Les tests exécutés couvrent notamment les règles métier, cotisations, pénalités, versements, authentification, verrouillage PIN, droits par rôle, notifications multicanales, sessions/CSRF, USSD, échappement HTML, scénario Song-Taaba, architecture et cloisonnement. Le scénario PostgreSQL complet a réussi.

## 4. Q-11 — état exact de l'anomalie PDF

`src/sortie/PdfRecu.java` charge `/polices/DejaVuSans.ttf` et `/polices/DejaVuSans-Bold.ttf`. Sur la branche de la PR #3 et sa branche cible `feature/nandja-lot-entree-auth-notifications`, ces ressources sont absentes ; le test PDF a reproduit une `NullPointerException` dans `PDType0Font.load`.

**Évolution constatée le 25 décembre :** les deux fichiers de police ont depuis été ajoutés à la branche `main` par le commit `d49db81254d4a318e09e8afe88f0ef08ef4e1fc4`. Toutefois, la PR #3 cible `feature/nandja-lot-entree-auth-notifications`, qui ne contient toujours pas ces fichiers. Q-11 est donc corrigée sur `main`, mais demeure bloquante dans l'environnement de la PR #3 tant que la correction n'a pas été intégrée à sa branche cible.

Le test QR indépendant du PDF réussit. Les deux tests PDF restent ignorés dans la branche de la PR ; ils devront être réactivés et exécutés après intégration de la correction de polices.

## 5. Environnements et intégration PostgreSQL vérifiés

Sur le runner Linux propre, la CI a réussi à :

- démarrer PostgreSQL avec le `docker-compose.yml` du projet ;
- créer la base isolée `fasotontine_test` ;
- exécuter le script `test.sh` ;
- exécuter les tests PostgreSQL d'intégration ;
- démarrer l'application avec `lancer.sh` et obtenir une réponse HTTP 200 sur `/connexion` ;
- arrêter Docker Compose et supprimer le volume de données de test.

Le job Windows GitHub Actions du run **51847480535** a également réussi. Le runner Windows a démarré PostgreSQL 17 préinstallé, exécuté `test.bat` avec `BUILD SUCCESS`, puis lancé l'application via `lancer.bat` ; la page `/connexion` a répondu HTTP 200. Les deux jobs confirment 82 tests, 80 réussis, 2 ignorés, 0 échec et 0 erreur.

## 6. Essais encore non réalisés ou bloqués

- QR photographié avec un vrai téléphone et import de la photo : non réalisé ; les tests automatisés QR passent, mais les tests PDF/QR Web restent bloqués dans la branche de la PR par Q-11 ;
- recette manuelle complète par un utilisateur sur une machine physique neuve : non réalisée ; les runners CI propres ne remplacent pas cette recette ;
- macOS et montée en charge : non testés ;
- intégration de la correction de polices de `main` vers la branche cible de la PR #3, puis réactivation et exécution des deux tests PDF : en attente de synchronisation de la branche cible.

## 7. Conclusion et statut de la PR

Les dix fichiers Java du dossier personnel sont intégrés, les 53 annotations d'origine ont été retrouvées, et 82 tests ont été exécutés : 80 réussis, 2 ignorés explicitement, 0 échec et 0 erreur. Le contrôle QR indépendant, les tests métier, les notifications, l'USSD, les pages non PDF et le scénario PostgreSQL ont réussi.

La PR #3 reste en brouillon tant que Q-11 n'est pas résolue dans sa branche cible et que les deux tests PDF/QR ne sont pas réactivés avec succès. La recette physique QR et la recette complète sur machine neuve restent également à effectuer. La PR n'a pas été fusionnée : Yasser conserve la validation et la fusion finales.
