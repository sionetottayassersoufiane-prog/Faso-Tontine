# Fiches de comparaison — groupes 4 et 5

## Sources disponibles et limite

Le dossier de répartition du groupe 3 et le rapport de travail décrivent les thèmes de comparaison, mais aucun compte rendu d'échange, dépôt technique ou document produit par les groupes 4 et 5 n'est joint aux éléments consultés. Les informations ci-dessous sont donc limitées aux descriptions de cadrage fournies au groupe 3 ; elles ne constituent pas une validation indépendante des architectures effectivement livrées par ces groupes.

## Groupe 4 — F6 Notifications

| Point | Information disponible |
|---|---|
| Fonction étudiée | F6 — Notifications multicanal |
| Description attribuée au groupe 4 dans le dossier de cadrage | Service de notification séparé consommant une file |
| Choix du groupe 3 | Port `Notificateur`, file stockée en base, traitement dans l'application |
| Avantage théorique à examiner | Séparation du service de notification et possibilité de le faire évoluer indépendamment |
| Points à vérifier avec le groupe 4 | Protocole d'échange, mécanisme de file, gestion des échecs et doublons, déploiement, supervision, résultats des tests |
| Conclusion comparative | Non arrêtée : aucune preuve du fonctionnement ou des résultats du groupe 4 n'est disponible. |

## Groupe 5 — F10 Accès USSD

| Point | Information disponible |
|---|---|
| Fonction étudiée | F10 — Accès USSD |
| Description attribuée au groupe 5 dans le dossier de cadrage | Nouveau point d'entrée sur une API existante, dans une approche client-serveur mobile |
| Choix du groupe 3 | Adaptateur entrant USSD appelant les mêmes services du cœur hexagonal |
| Avantage théorique à examiner | Réutilisation des cas d'utilisation et séparation du canal mobile des règles métier |
| Points à vérifier avec le groupe 5 | API utilisée, gestion des sessions, limites des écrans USSD, sécurité, gestion des délais opérateur, essais réels et résultats |
| Conclusion comparative | Non arrêtée : aucune preuve du fonctionnement ou des résultats du groupe 5 n'est disponible. |

## Conclusion et éléments nécessaires

Le groupe 3 peut expliquer ses propres choix techniques, mais ne peut pas conclure sur les performances, les avantages constatés ou les difficultés des groupes jumeaux sans échange ou documentation de leur part.

Pour clôturer ces fiches, ajouter pour chaque groupe : date de l'échange, noms ou fonctions des interlocuteurs, support consulté (dépôt, démonstration ou rapport), réponses factuelles et validation de la synthèse par le groupe concerné. Aucun résultat n'est inventé dans cette version.
