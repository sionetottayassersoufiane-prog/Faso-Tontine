# Rapport qualité — contribution de Cédric

**Date de mise à jour : 26 décembre 2026**  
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

La dernière exécution complète vérifiée est le run GitHub Actions **51852114832**, sur le commit `d235d90fab902411bc0b7e50ebfc1f97c1d50c0e`. Les deux jobs Linux et Windows sont terminés avec **success**. Les journaux Maven indiquent 76 tests Surefire et 6 tests Failsafe, tous réussis :

| Suite | Exécutés | Réussis | Ignorés |
|---|---:|---:|---:|
| Règles RG01 à RG11 et cas associés | 23 | 23 | 0 |
| Tests personnels RG01 de Cédric | 3 | 3 | 0 |
| Notifications F6 | 7 | 7 | 0 |
| Menu USSD F10 | 6 | 6 | 0 |
| Reçus et QR FasoVerify | 9 | 9 | 0 |
| Architecture et cloisonnement | 3 | 3 | 0 |
| Scénario Song-Taaba PostgreSQL | 1 | 1 | 0 |
| Pages Web | 5 | 5 | 0 |
| Tests déjà présents sur la branche : authentification/autorisations, sécurité HTML et service de notifications | 25 | 25 | 0 |
| **Total Maven (Surefire + Failsafe)** | **82** | **82** | **0** |

**Bilan final : 82 réussites, 0 test ignoré, 0 échec, 0 erreur.** Les deux tests précédemment ignorés sont désormais exécutés et réussis : `FasoVerifyTest.lePdfEstUnA5DontLeQrSeRelit` (inclus dans les 9 tests FasoVerify) et `PagesWebIT.unRecuSeTelechargeEtSeVerifieParImage` (inclus dans les 5 tests PagesWeb).

Les tests exécutés couvrent notamment les règles métier, cotisations, pénalités, versements, authentification, verrouillage PIN, droits par rôle, notifications multicanales, sessions/CSRF, USSD, échappement HTML, scénario Song-Taaba, architecture et cloisonnement. Le scénario PostgreSQL complet a réussi.

## 4. Q-11 — état exact de l'anomalie PDF

`src/sortie/PdfRecu.java` charge `/polices/DejaVuSans.ttf` et `/polices/DejaVuSans-Bold.ttf`. Sur la branche de la PR #3, les ressources sont maintenant présentes dans `src/ressources/polices/`. Elles ont été récupérées octet pour octet depuis `main`, où elles avaient été ajoutées par le commit `d49db81254d4a318e09e8afe88f0ef08ef4e1fc4` : aucun fichier de police en double n'a été créé et aucun code de production n'a été modifié.

Le commit `d235d90fab902411bc0b7e50ebfc1f97c1d50c0e` ajoute les deux ressources à la branche de la PR et retire les deux conditions `assumeTrue` qui neutralisaient les tests. Q-11 est résolue dans la branche testée : les deux contrôles PDF/QR passent sous Linux et Windows.

Le test QR indépendant du PDF et les deux parcours PDF/QR complets réussissent. La génération PDF, la taille A5, l'extraction du texte et la lecture du QR depuis l'image du PDF sont vérifiées.

## 5. Environnements et intégration PostgreSQL vérifiés

Sur le runner Linux propre, la CI a réussi à :

- démarrer PostgreSQL avec le `docker-compose.yml` du projet ;
- créer la base isolée `fasotontine_test` ;
- exécuter le script `test.sh` ;
- exécuter les tests PostgreSQL d'intégration ;
- démarrer l'application avec `lancer.sh` et obtenir une réponse HTTP 200 sur `/connexion` ;
- arrêter Docker Compose et supprimer le volume de données de test.

Le job Windows GitHub Actions du run **51852114832** a également réussi. Le runner Windows a démarré PostgreSQL 17 préinstallé, exécuté `test.bat` avec `BUILD SUCCESS`, puis lancé l'application via `lancer.bat` ; la page `/connexion` a répondu HTTP 200. Les deux jobs confirment 82 tests, 82 réussis, 0 ignoré, 0 échec et 0 erreur.

## 6. Essais encore non réalisés ou bloqués

- QR photographié avec un vrai téléphone et import de la photo : non réalisé ; les tests automatisés PDF/QR et le téléversement d'image générée depuis le PDF passent, mais la recette avec un appareil physique reste distincte ;
- recette manuelle complète par un utilisateur sur une machine physique neuve : non réalisée ; les runners CI propres ne remplacent pas cette recette ;
- macOS et montée en charge : non testés ;
- Q-11 : résolue dans la branche de la PR ; les deux tests PDF/QR ont été réactivés et réussissent sur Linux et Windows.

## 7. Conclusion et statut de la PR

Les dix fichiers Java du dossier personnel sont intégrés, les 53 annotations d'origine ont été retrouvées, et les 82 tests sont maintenant réussis : 82 réussites, 0 ignoré, 0 échec et 0 erreur. Les deux tests PDF/QR auparavant ignorés passent. Les jobs Linux et Windows du run 51852114832 sont tous deux réussis.

Q-11 est résolue et les critères automatisés de cette correction sont satisfaits. La recette avec un vrai téléphone, la recette complète sur machine physique neuve, macOS et la montée en charge restent hors des vérifications automatisées réalisées ici. La PR est prête pour la revue de Yasser ; elle n'a pas été fusionnée.
