# Suivi Kanban — groupe 3

Tableau de suivi : https://trello.com/b/jbwMaKao/faso-tontine

## Colonnes et limites

Le tableau comporte six colonnes, dans cet ordre :

1. À faire
2. Analyse
3. En cours
4. Revue
5. Test
6. Terminé

Limites de travail en cours : **2 cartes maximum dans « En cours »** et **2 cartes maximum dans « Revue »**.

## Règles de circulation

- Une nouvelle carte est tirée uniquement lorsqu'une place se libère.
- Lorsque « Revue » atteint sa limite, l'équipe relit les cartes avant d'en démarrer une nouvelle.
- L'auteur d'une carte ne réalise pas sa propre relecture.
- Les cartes bloquées sont examinées pendant la revue de flux.

## Revue de flux

À chaque séance, prévoir une revue de flux de 15 minutes. Le compte rendu doit mentionner la date réelle de la séance, les cartes examinées, les blocages constatés et les décisions prises. Ne pas reconstituer les dates après coup.

## Historique des cartes et mesures

Le fichier `docs/cartes.csv` contient les cartes, leurs responsables et une colonne de date pour chaque étape. Saisir une date au format `AAAA-MM-JJ` uniquement le jour où la carte entre dans l'étape correspondante.

Lancer ensuite :

```bash
java docs/FluxKanban.java docs/cartes.csv
```

L'outil calcule :
- le **lead time** : de « À faire » à « Terminé » ;
- le **cycle time** : de « En cours » à « Terminé » ;
- les moyennes des délais calculables ;
- le diagramme de flux cumulé `docs/flux-cumule.svg`, dès que des dates réelles sont renseignées.

Les cellules de dates laissées vides ne constituent pas des preuves de passage : elles doivent être complétées au fil du travail, à partir du tableau réellement tenu à jour.

## Captures et compte rendu

Conserver une capture datée du tableau à chaque séance et ajouter au rapport les captures réellement prises. Le présent fichier décrit les règles de suivi ; il ne remplace ni les captures, ni les comptes rendus des séances.
