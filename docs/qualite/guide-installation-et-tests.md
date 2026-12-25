# Guide d'installation et d'exécution des tests — FasoTontine

## Prérequis

- JDK 17 ou plus ;
- Maven 3.8 ou plus ;
- PostgreSQL 14 ou plus, ou Docker ;
- une connexion Internet lors du premier téléchargement des dépendances Maven.

## Préparer PostgreSQL avec Docker

Depuis la racine du dépôt :

```bash
docker compose up -d
docker compose exec base createdb -U fasotontine fasotontine_test
```

Le service PostgreSQL du fichier `docker-compose.yml` crée la base applicative `fasotontine`. La commande `createdb` ajoute la base dédiée aux tests d'intégration.

Sans Docker, créer le rôle et les bases depuis `psql` avec un compte administrateur :

```sql
CREATE ROLE fasotontine LOGIN PASSWORD 'fasotontine';
CREATE DATABASE fasotontine OWNER fasotontine;
CREATE DATABASE fasotontine_test OWNER fasotontine;
```

## Démarrer l'application

- Windows : double-cliquer sur `lancer.bat` ou l'exécuter depuis le terminal ;
- Linux/macOS : exécuter `./lancer.sh`.

Puis ouvrir `http://localhost:7070` dans le navigateur.

## Exécuter les tests

- Windows : `test.bat` ;
- Linux/macOS : `./test.sh` ;
- toutes plateformes : `mvn --batch-mode --no-transfer-progress clean verify`.

Les scripts définissent les variables suivantes par défaut :

- `FASOTONTINE_TEST_DB_URL=jdbc:postgresql://localhost:5432/fasotontine_test`
- `FASOTONTINE_TEST_DB_USER=fasotontine`
- `FASOTONTINE_TEST_DB_PASSWORD=fasotontine`

La base `fasotontine_test` est une base de test dédiée. Les tests d'intégration peuvent supprimer et recréer les tables qu'ils utilisent. **Ne jamais configurer ces variables vers une base de production ou une base contenant des données à conserver.**

## Limites de recette

La réussite de la compilation et des tests automatisés ne remplace pas les essais manuels sur une machine Windows propre, le parcours complet du navigateur, un réseau mobile réel ou la lecture d'un QR code photographié avec un téléphone.
