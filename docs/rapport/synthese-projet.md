# Rapport de synthèse — FasoTontine, groupe 3

**État documentaire au 26 décembre 2026**  
**Dépôt :** https://github.com/sionetottayassersoufiane-prog/Faso-Tontine

## 1. Présentation du projet

FasoTontine vise à assister la gestion d'une tontine rotative. Le scénario de référence décrit Song-Taaba : 12 membres, une cotisation hebdomadaire de 5 000 FCFA et une cagnotte de 60 000 FCFA attribuée à tour de rôle. Le projet cherche à améliorer la traçabilité des cotisations, des retards, des bénéficiaires et des corrections.

Le périmètre annoncé au groupe 3 comprend F1 (tontines et membres), F2 (cotisations et pénalités), F3 (tours et versements), F4 (authentification et rôles), F6 (notifications) et F10 (USSD simulé).

## 2. Organisation de l'équipe

Le dossier de répartition présente les responsabilités suivantes :

- SIONE Totta Yasser Soufiane : architecture et développement ;
- AKPO Okaté Nandja : développement ;
- KOARA Doriane : coordination Kanban, rédaction et secrétariat ;
- KABORE Kiswendsida Cédric : qualité et tests.

Les contributions techniques doivent être rapprochées des commits et des revues GitHub avant d'attribuer individuellement un fichier ou une fonctionnalité.

## 3. Conception retenue

Le dossier décrit une architecture hexagonale en Java 17 avec PostgreSQL. Le domaine est organisé autour des tontines, membres, opérations, tours, messages et reçus. Les adaptateurs de sortie assurent la persistance JDBC et les services techniques. Les paiements mobiles et les canaux de notification sont prévus comme simulations.

Les documents UML publiés dans `docs/conception/` représentent cette conception cible. Ils ne doivent pas être interprétés comme la preuve que tous les adaptateurs sont déjà présents dans le code.

## 4. Éléments effectivement repérés dans le dépôt

La revue du code retrouve notamment :

- `ServiceTontines` : création, inscription, modification et désactivation des membres, contrôle des rôles et des règles d'inscription ;
- `ServiceCotisations` : enregistrement et correction des opérations, état des périodes et calculs liés aux pénalités ;
- `ServiceTours` : tirage ou fixation de l'ordre, calendrier et contrôle des versements ;
- `ServiceRecus` : émission, consultation et vérification des reçus ;
- des interfaces de dépôt et adaptateurs JDBC ;
- `src/ressources/schema.sql` : tables des tontines, membres, comptes, opérations, tours, messages, reçus et vérifications.

Ces constats sont des observations de fichiers et de méthodes. Ils ne remplacent pas une compilation ou une recette fonctionnelle.

## 5. Écarts bloquants constatés

L'arborescence examinée ne contient pas `src/entree`, `src/demarrage/Main.java` ni `tests/`. Le manifeste Maven désigne pourtant `demarrage.Main` comme point d'entrée. `Composition.java` référence également des classes non retrouvées dans le dépôt examiné, notamment `CanalSimule`, `ServiceAuthentification` et `ServiceNotifications`.

En l'état, le démarrage complet, l'interface web, le parcours USSD et la suite de tests ne peuvent pas être reproduits à partir des fichiers publiés. Le poste de revue ne disposait pas de Maven ; aucune réussite de construction Maven n'est donc déclarée.

## 6. Gestion Kanban

Le tableau est prévu avec six colonnes et deux limites WIP : deux cartes maximum en cours et deux en revue. Une revue de flux de 15 minutes est prévue à chaque séance.

Le fichier `docs/cartes.csv` contient les cartes et leurs responsables, mais les colonnes de dates sont vides. Le programme `docs/FluxKanban.java` ne peut donc pas calculer de lead time ou de cycle time réels ni produire un diagramme de flux cumulé fondé sur l'historique de l'équipe.

Aucun indicateur chiffré n'est publié dans ce rapport tant que les dates réelles ne sont pas disponibles.

## 7. Tests et recette

Le rapport de travail fourni dans le dossier personnel mentionne 53 tests réussis sur 53 lors d'un relevé du 24 décembre 2026. Toutefois, les fichiers de tests et journaux correspondants ne sont pas présents dans l'arborescence du dépôt examinée. Ce résultat est donc rapporté comme une mention du dossier, et non comme une preuve reproduite depuis GitHub.

La recette doit être relancée lorsque les classes manquantes, le point d'entrée et les tests seront publiés.

## 8. Comparaison avec les groupes 4 et 5

Le dossier propose de comparer F6 avec le groupe 4 (microservices) et F10 avec le groupe 5 (client-serveur mobile). Aucun dépôt ou compte rendu technique vérifiable de ces deux groupes n'a été fourni dans les sources examinées. Les différences, avantages et difficultés observés restent donc à documenter à partir de sources réelles. Voir [les fiches de comparaison](../comparaison-groupes.md).

## 9. Décisions et validations

L'ADR-001 documente le choix de Java à la place de Python/Flask/SQLAlchemy. Son statut dans `docs/decisions.md` reste « à faire valider par l'encadrant ». Le nom de l'encadrant et celui de l'établissement ne sont pas renseignés dans le fichier `equipe.tex` du dossier personnel. Aucune approbation n'est présumée.

## 10. Conclusion

Les documents de cadrage, de spécification, de conception et de suivi sont maintenant structurés dans le dépôt. Le rapport décrit les parties de code observées et distingue explicitement les éléments encore non vérifiables.

La finalisation complète du rapport et la déclaration d'une application fonctionnelle nécessitent encore la publication du point d'entrée, des adaptateurs manquants et des tests, la production des preuves Kanban réelles, la validation de l'ADR-001 et les informations vérifiées des groupes 4 et 5.
