# Suivi Kanban — Faso Tontine

**Période de projet déclarée :** 19 au 28 décembre 2026. **Source :** [tableau Trello](https://trello.com/b/jbwMaKao/faso-tontine), 89 événements (32 créations et 57 déplacements), extrait au dernier mouvement du 28/12/2026 à 09:13:21 UTC.

Les premières cartes ont été enregistrées le 25/12. Aucune observation Trello n’existe pour les 19–24. Les états du 26 et 27 sont inchangés d'après le journal. Le 28/12, le calendrier a été corrigé pour couvrir les 10 jours du projet déclaré, du 19 au 28 décembre. Les 32 cartes ont une échéance révisée ; les dates réelles de création et de mouvement restent inchangées. Le CSV cartes.csv décrit l’ancien relevé historique, tandis que calendrier-19-28.csv contient les échéances révisées. Aucune date de réalisation n'a été antidatée.

## État relevé le 28/12

| À faire | Analyse | En cours | Revue | Test | Terminé |
|---:|---:|---:|---:|---:|---:|
| 6 | 6 | 2 | 2 | 4 | 12 |

12/32 cartes dans Terminé (37,5 %), clôture technique fondée sur les livrables et les preuves GitHub. Les 32 cartes étaient déjà cochées comme complètes avant la révision ; ces coches déclaratives ne sont pas une validation indépendante. Les 20 autres cartes conservent une étape de contrôle. Les PR [1](https://github.com/sionetottayassersoufiane-prog/Faso-Tontine/pull/1), [2](https://github.com/sionetottayassersoufiane-prog/Faso-Tontine/pull/2), [3](https://github.com/sionetottayassersoufiane-prog/Faso-Tontine/pull/3) et [5](https://github.com/sionetottayassersoufiane-prog/Faso-Tontine/pull/5) sont fusionnées. La PR 4 a été fermée sans fusion. La PR 5 a été fusionnée après réussite des jobs Linux et Windows (run 52292514946). Le commit de référence contrôlé avant les mises à jour documentaires de clôture (`5d8f9d402b45dcc908a9cb6befd20c333e8d5f37`) a une CI réussie (run 52386852908).

## Délais mesurés

- Lead time moyen : **70,08 heures (2,92 jours)**, 12 cartes, de la création Trello à la dernière entrée dans Terminé.
- Cycle time strict (première entrée En cours → dernière entrée Terminé) : **non calculable**, aucune des 12 cartes terminées n'a de passage En cours enregistré.
- Indicateur de remplacement : **62,36 heures (2,60 jours)**, 7 cartes ayant une première entrée En cours, Revue ou Test documentée. Il s'agit d'un délai écoulé, attente et réouvertures incluses, pas de temps de travail effectif. Ne pas présenter cette valeur comme un cycle time strict.

Les mouvements de clôture du 28/12 résultent du rapprochement avec les preuves existantes et ne datent pas nécessairement la réalisation du travail. Le QR photographié avec un téléphone, la recette manuelle sur poste neuf, les essais macOS/charge (si exigés) et la remise finale restent à justifier. L'autorisation Java est confirmée par le chef de projet ; la pièce écrite n'est pas jointe. Les comparaisons intergroupes sont mises de côté par décision du groupe.

## Fichiers

- [Historique des événements](historique.csv), [cartes et délais](cartes.csv), [effectifs journaliers](effectifs.csv).
- [Diagramme de flux cumulé](flux-cumule.svg).
- Les cinq SVG `etat-*.svg` sont des reconstitutions d'états à des instants réellement journalisés. Il ne s'agit pas de captures d'écran de l'interface native ni de preuves de dates de travaux antérieures au 25 décembre.

## Calendrier corrigé le 28 décembre

- [Échéances révisées des 32 cartes](calendrier-19-28.csv)
- [Vue du calendrier du 19 au 28 décembre](calendrier-19-28.svg)
- [Vue reconstituée du tableau après correction](etat-28-12-echeances-corrigees.svg)

Cette répartition est une correction de calendrier effectuée le 28 décembre, pas une preuve d'états Trello avant sa création le 25. Les captures et reconstitutions historiques originales, le CFD et les délais observés ne sont pas antidatés.

## Vues détaillées du tableau après correction

- [Partie gauche](etat-28-12-echeances-corrigees.svg)
- [Partie droite](etat-28-12-echeances-corrigees-droite.svg)
- [Suite de la colonne Terminé](etat-28-12-echeances-corrigees-fin.svg)

Ces trois vues reconstituées à partir des 32 cartes présentent les échéances corrigées et les compteurs de commentaires et de checklists observés après correction. Elles reproduisent les principaux éléments graphiques de l'interface Trello sans constituer des captures d'écran natives. Les coches indiquent l'état déclaré des cartes, pas une validation indépendante. Les vues historiques précédentes ne sont pas modifiées rétrospectivement par ces compteurs.
