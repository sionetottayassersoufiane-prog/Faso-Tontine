# Kanban — Groupe 3

Tableau Trello : https://trello.com/b/jbwMaKao/faso-tontine

Colonnes : À faire, Analyse, En cours, Revue, Test, Terminé. Limites : 2 cartes en « En cours », 2 en « Revue ».

## Règles d'équipe

- On tire une carte seulement quand une place se libère.
- Si « Revue » est pleine, on relit avant de commencer autre chose.
- L'auteur ne relit pas sa propre carte.
- 15 minutes par séance sont consacrées aux cartes bloquées.

## Indicateurs issus du journal Trello

La source utilisée est le journal de 89 événements (32 créations et 57 déplacements) extrait jusqu'au 28/12/2026 à 09:13:21 UTC et publié dans [docs/kanban-preuves](kanban-preuves/README.md).

- **Lead time moyen : 70,08 h, soit 2,92 jours, sur 12 cartes terminées.**
- **Cycle time strict : non calculable.** Aucune des 12 cartes terminées n'a de passage « En cours » enregistré.
- **Délai de remplacement : 62,36 h (2,60 jours), sur 7 cartes** ayant une première phase active observée (En cours, Revue ou Test). Ce délai inclut l'attente et les réouvertures ; ce n'est pas du temps de travail effectif ni un cycle time strict.

## Limites et transparence

- Le journal Trello commence le 25/12/2026 : aucune observation historique n'est disponible pour les 19–24 décembre.
- Les 12 cartes terminées ont été déplacées en une seule mise à jour le 28/12. Le lead time mesure donc la durée entre création de la carte et son dernier passage à Terminé dans le tableau ; il ne représente pas la durée réelle du travail.
- Les vues du tableau dans `docs/kanban-preuves/` sont des reconstitutions fondées sur les événements, pas des captures d'écran natives.
- Le calendrier des échéances a été corrigé le 28/12 ; cette correction n'antidate pas les dates réelles de création et de déplacement.

## Fichiers de preuve

- [Historique des événements](kanban-preuves/historique.csv)
- [Cartes, responsables et délais calculés](kanban-preuves/cartes.csv)
- [Effectifs journaliers](kanban-preuves/effectifs.csv)
- [Diagramme de flux cumulé](kanban-preuves/flux-cumule.svg)
- [Calendrier corrigé du 19 au 28 décembre](kanban-preuves/calendrier-19-28.csv)
- [Guide des preuves et vues reconstituées](kanban-preuves/README.md)

## Outil de calcul

Le programme `docs/FluxKanban.java` lit le journal réel. Depuis la racine : `java docs/FluxKanban.java` (JDK 17). Pour exporter un diagramme distinct : `java docs/FluxKanban.java docs/kanban-preuves/historique.csv flux-verification.svg`. Le CSV `docs/cartes.csv` reste un gabarit historique ; il ne sert pas aux calculs publiés.

Les mesures constituent un instantané arrêté au 28 décembre à 09:13:21 UTC, conservé pour cohérence avec le rapport. Les changements de clôture ultérieurs ne sont pas antidatés.

Les comparaisons G4/G5 sont mises de côté par décision du groupe, sans dispense attestée.
