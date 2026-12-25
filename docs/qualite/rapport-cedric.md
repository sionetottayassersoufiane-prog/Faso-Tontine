# Rapport qualité — contribution de Cédric

**Date de mise à jour : 25 décembre 2026**  
**Dépôt :** `sionetottayassersoufiane-prog/Faso-Tontine`  
**Branche :** `feature/cedric-qualite-tests`  
**Pull request :** #3

## 1. Périmètre et fichiers intégrés

Le dossier personnel a été relu : instructions, guide d'installation, rapport de tests, inventaire `jdeps`, scripts et dix fichiers Java. Les classes de tests et les deux classes d'assistance du ZIP sont maintenant présentes dans le dépôt :

- `ArchitectureTest.java`, `CloisonnementAdaptateursTest.java` ;
- `ReglesDeGestionTest.java`, `Memoire.java`, `JeuSongTaaba.java` ;
- `NotificationsTest.java`, `MenuUssdTest.java`, `FasoVerifyTest.java` ;
- `PagesWebIT.java`, `ScenarioSongTaabaIT.java`.

Les scripts `test.bat` et `test.sh`, le guide Markdown, le registre des anomalies, l'inventaire des dépendances, les sources LaTeX autonomes du guide et du rapport et le présent rapport sont également publiés. Les sources LaTeX ont été compilées avec pdfLaTeX ; les sources initiales du ZIP dépendaient de `preambule.tex` et `equipe.tex`, absents de l'archive. Le README renvoie vers ces livrables.

## 2. Écart entre 53 tests annoncés et 52 précédemment comptés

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

L'écart antérieur de 52 n'était pas un test manquant : il provenait d'un comptage erroné de **22 au lieu de 23** annotations dans `ReglesDeGestionTest.java`. La 23e méthode est `unMembreNeVoitPasLesNumerosDesAutres`. `Memoire.java` et `JeuSongTaaba.java` sont des aides de test, sans annotation `@Test`.

Pour isoler le contrôle QR du problème de police PDF, un test supplémentaire a été ajouté à `FasoVerifyTest`. La suite issue du ZIP comporte donc désormais 54 méthodes de test.

## 3. Résultats Maven réellement obtenus

Exécution GitHub Actions sur le commit `a0eb3e89a419ebd9ee75b9dd06d4dd6794b1f4f0`, run **51846597167**, job Linux terminé avec **BUILD SUCCESS** :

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

**Bilan : 80 réussites, 2 tests ignorés explicitement, 0 échec, 0 erreur.** Les 2 tests ignorés sont les contrôles PDF dépendant des polices absentes : `FasoVerifyTest.lePdfEstUnA5DontLeQrSeRelit` et `PagesWebIT.unRecuSeTelechargeEtSeVerifieParImage`. Ils ne sont pas comptés comme réussis.

Les tests exécutés couvrent notamment les règles métier, cotisations, pénalités, versements, authentification, verrouillage PIN, droits par rôle, notifications multicanales, sessions/CSRF, USSD, échappement HTML, scénario Song-Taaba, architecture et cloisonnement. Le scénario PostgreSQL complet a réussi.

## 4. Anomalie détectée dans une autre contribution

**Q-11 — génération PDF bloquée par des polices absentes.** `src/sortie/PdfRecu.java` charge `/polices/DejaVuSans.ttf` et `/polices/DejaVuSans-Bold.ttf`, mais le dépôt ne contient que `src/ressources/polices/LICENCE.txt`. Le premier essai PDF a reproduit une `NullPointerException` dans `PDType0Font.load`. Cette anomalie appartient au composant de génération PDF du projet ; elle est documentée dans `anomalies-et-limites.md` et n'a pas été corrigée dans le lot du testeur.

Le test QR indépendant du PDF réussit. Les deux tests PDF restent ignorés tant que les ressources de police ne sont pas fournies ; il faudra les réactiver après correction de Q-11.

## 5. Environnements vérifiés

Sur le runner Linux propre, la CI a réussi à :

- démarrer PostgreSQL avec le `docker-compose.yml` du projet ;
- créer la base isolée `fasotontine_test` ;
- exécuter le script `test.sh` ;
- exécuter les tests PostgreSQL d'intégration ;
- démarrer l'application avec `lancer.sh` et obtenir une réponse HTTP 200 sur `/connexion` ;
- arrêter Docker Compose et supprimer le volume de données de test.

Le job Windows GitHub Actions a également réussi sur le commit `377bea9df96f98a819474b9a62ef9ea0e161e7f6` (run **51847106460**). Le runner Windows a démarré PostgreSQL 17 préinstallé, exécuté `test.bat` avec `BUILD SUCCESS`, puis lancé l'application via `lancer.bat` ; la page `/connexion` a répondu HTTP 200. Les rapports Windows confirment eux aussi 82 tests, 80 réussis, 2 ignorés, 0 échec et 0 erreur.

## 6. Essais encore non réalisés ou bloqués

- photographie d'un QR de reçu avec un vrai téléphone et import de la photo : non réalisé ; la génération PDF est en outre bloquée par Q-11 ;
- recette manuelle complète par un utilisateur sur une machine physique neuve : non réalisée ; les runners propres CI ne remplacent pas cette recette ;
- macOS et montée en charge : non testés ;
- correction de Q-11 et réexécution des deux contrôles PDF : en attente de la contribution responsable des polices.

## 7. Conclusion et statut de la PR

Les fichiers de tests du ZIP sont intégrés, les 53 annotations d'origine ont été retrouvées et exécutées sauf les deux cas PDF explicitement ignorés pour une anomalie de ressource du projet. Le contrôle QR indépendant, les tests métier, les notifications, l'USSD, les pages non PDF et le scénario PostgreSQL ont été exécutés.

La PR #3 reste en brouillon tant que Q-11 et la recette physique QR ne sont pas levés. Elle n'a pas été fusionnée : Yasser conserve la validation et la fusion finales.
