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
