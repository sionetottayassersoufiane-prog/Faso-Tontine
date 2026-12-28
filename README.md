# Faso Tontine

Application de gestion des tontines — projet de groupe 3.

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

Le rapport qualité documente 82 tests réussis. La CI du commit documentaire `3eca9f27bc6895991ec4588d2222fdb5b0a337aa` est réussie ([run 52397504086](https://github.com/sionetottayassersoufiane-prog/Faso-Tontine/actions/runs/52397504086)). La mise à jour de clôture suivante est également validée par la CI ([run 52397821760](https://github.com/sionetottayassersoufiane-prog/Faso-Tontine/actions/runs/52397821760)). Le logiciel est un prototype pédagogique : paiements et notifications simulés. L'autorisation de Java est confirmée par le chef de projet (pièce écrite non jointe). Les comparaisons G4/G5 sont mises de côté par décision du groupe. La recette physique et la remise officielle restent à effectuer. Les fichiers PDF, le PowerPoint et les images de rendu du paquet de clôture ne sont pas encore tous publiés comme binaires dans ce dépôt.

