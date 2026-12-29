# Faso Tontine

Application de gestion des tontines — projet de groupe 3.

## Livrables du groupe 3

- [Rapport du groupe 3 (PDF)](docs/livrables/Rapport_FasoTontine_G3.pdf)
- [Soutenance (PowerPoint)](docs/livrables/Soutenance_FasoTontine_G3.pptx)
- [Soutenance (PDF)](docs/livrables/Soutenance_FasoTontine_G3.pdf)
- [Rapport de tests (PDF)](docs/livrables/Rapport_de_tests_G3.pdf)
- [Guide d’installation (PDF)](docs/livrables/Guide_installation_G3.pdf)
- [Note de cadrage (PDF)](docs/livrables/Note_de_cadrage_G3.pdf)
- [Annexe Kanban · reconstitutions (PDF)](docs/livrables/Annexe_Kanban_reconstitutions.pdf)

[Sources LaTeX](docs/livrables/sources) · [Diagrammes et illustrations](docs/livrables/sources/images) · [Vues Kanban reconstituées](docs/kanban-preuves/vues)

## Prérequis

- JDK 17 ou plus ;
- Maven 3.8 ou plus ;
- PostgreSQL 14 ou plus, ou Docker.

## Démarrage rapide

1. Préparer PostgreSQL avec Docker : `docker compose up -d`.
2. Démarrer l'application :
   - Windows : `lancer.bat` ;
   - Linux/macOS : `./lancer.sh`.
3. Ouvrir `http://localhost:7070`.

## Exécuter les tests

La suite utilise une base dédiée nommée `fasotontine_test`. Créer cette base avant de lancer les tests :

```bash
docker compose exec base createdb -U fasotontine fasotontine_test
```

Puis exécuter :

- Windows : `test.bat` ;
- Linux/macOS : `./test.sh` ;
- toutes plateformes : `mvn --batch-mode --no-transfer-progress clean verify`.

**Attention :** les tests d'intégration peuvent supprimer les tables de la base de test. Ne jamais utiliser une base de production.

## Documentation qualité

- [Guide d'installation et d'exécution des tests](docs/qualite/guide-installation-et-tests.md)
- [Rapport qualité de Cédric](docs/qualite/rapport-cedric.md)
- [Registre des anomalies et limites](docs/qualite/anomalies-et-limites.md)
- [Inventaire des dépendances du cœur métier](docs/qualite/dependances.txt)
- [Sources LaTeX autonomes du guide et du rapport](docs/qualite/source/README.md)

## Dossier du groupe 3

Période déclarée : 19–28 décembre 2026. Les PR 1, 2, 3 et 5 sont fusionnées. Le lot documentaire a été intégré par le commit `b4e3ca15c7f683c0b71c0e9b85e05cdc1ca3cd7d`.

- [Note de cadrage](docs/note-de-cadrage.md)
- [Cahier des charges](docs/cahier-des-charges.md)
- [Conception UML](docs/conception/README.md)
- [Synthèse](docs/rapport/synthese-projet.md)
- [État des livrables](docs/rapport/etat-des-livrables.md)
- [Kanban et preuves](docs/kanban-preuves/README.md)
- [Calcul des délais](docs/kanban.md)
- [Bilan de clôture technique](docs/rapport/bilan-cloture.md)

Le rapport qualité documente 82 tests réussis. La CI du commit documentaire contrôlé `938c7db63c42c4fc82662a17e46bda183d970dd2` est réussie ([run 52399184197 — n° 139](https://github.com/sionetottayassersoufiane-prog/Faso-Tontine/actions/runs/52399184197)). Le logiciel est un prototype pédagogique : paiements et notifications simulés. L'autorisation de Java est confirmée par le chef de projet (pièce écrite non jointe). Les comparaisons G4/G5 sont mises de côté par décision du groupe. La recette physique et la remise officielle restent à effectuer.
