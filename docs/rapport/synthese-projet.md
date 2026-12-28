# Rapport de synthèse — FasoTontine, groupe 3

**Version documentaire : 28 décembre 2026**  
**Dépôt :** https://github.com/sionetottayassersoufiane-prog/Faso-Tontine  
**Tableau de suivi :** https://trello.com/b/jbwMaKao/faso-tontine

## 1. Contexte et objectif

FasoTontine est un projet pédagogique de gestion d'une tontine rotative, illustré par le scénario Song-Taaba : 12 membres, une cotisation hebdomadaire de 5 000 FCFA et une cagnotte de 60 000 FCFA versée à tour de rôle. Le projet vise à rendre les cotisations, retards, bénéficiaires, versements et corrections plus traçables.

## 2. Périmètre fonctionnel

Le groupe 3 prend en charge :
- F1 : tontines, membres et rôles ;
- F2 : cotisations, pénalités et corrections ;
- F3 : calendrier des tours et versements ;
- F4 : authentification et contrôle des autorisations ;
- F6 : notifications multicanal simulées ;
- F10 : accès USSD simulé ;
- bonus : reçus PDF et QR vérifiables (FasoVerify).

Les paiements Mobile Money et les notifications externes restent simulés. Le dépôt ne doit pas être présenté comme une plateforme financière en production.

## 3. Organisation de l'équipe

Le dossier de répartition attribue les responsabilités suivantes :
- SIONE Totta Yasser Soufiane : architecture, domaine et persistance ;
- AKPO Okaté Nandja : adaptateurs applicatifs, accès et notifications ;
- KOARA Dorianne : coordination Kanban, cadrage, documentation et secrétariat ;
- KABORE Kiswendsida Cédric : qualité, tests et recette.

Les fichiers applicatifs et les tests correspondants sont intégrés dans le dépôt. Les PR #2 et #3 sont fusionnées selon le suivi documentaire du projet. La PR #4 porte les livrables documentaires de cette contribution et reste ouverte pour la revue de Yasser.

## 4. Architecture et réalisation

Le projet est structuré en Java 17 avec Maven et PostgreSQL. Le cœur métier est séparé des adaptateurs entrants (pages web, API REST, USSD) et sortants (JDBC, paiement simulé, notifications, PDF et QR).

Les services présents dans le dépôt couvrent la gestion des tontines, cotisations, tours, notifications et reçus. Le schéma PostgreSQL conserve les opérations, messages, tours et vérifications. Les décisions d'architecture sont consignées dans `docs/decisions.md`.

L'ADR-001 documente l'écart au cadre initial Python/Flask/SQLAlchemy au profit de Java 17, du serveur HTTP du JDK et de JDBC. Son statut reste « à faire valider par l'encadrant » : aucune approbation n'est supposée.

## 5. Tests et qualité

Le rapport de Cédric documente le comptage des suites et le résultat final : **82 tests réussis, 0 ignoré, 0 échec et 0 erreur**. Les tests couvrent les règles RG01 à RG11, les notifications F6, le menu USSD F10, les reçus et QR FasoVerify, l'architecture, le scénario Song-Taaba avec PostgreSQL et les pages web.

Le commit de `main` examiné pour cette mise à jour (`f94149ec0ed9f97535421cd0d38765aa501ea22e`) dispose d'une exécution GitHub Actions terminée avec succès (run 52273074286). Le rapport qualité décrit également les exécutions Linux et Windows et les contrôles PDF/QR réactivés.

Ces résultats automatisés ne remplacent pas les essais physiques encore listés dans le registre qualité : QR photographié avec un téléphone, recette complète sur poste utilisateur, macOS et montée en charge.

## 6. Suivi Kanban

Le journal Trello disponible contient 89 événements (32 créations et 57 déplacements) à la date du 28 décembre 2026 à 09:13:21 UTC.

- Lead time moyen : **70,08 h (2,92 jours) sur 12 cartes terminées**.
- Cycle time strict : **non calculable**, aucun passage « En cours » enregistré pour les cartes terminées.
- Délai de première phase active observée à « Terminé » : **62,36 h (2,60 jours) sur 7 cartes**, indicateur de remplacement et non temps de travail effectif.

Le journal ne commence que le 25 décembre. Les 12 clôtures sont intervenues dans une seule mise à jour le 28 décembre. Les vues historiques sont des reconstitutions à partir du journal, pas des captures natives de Trello. Les fichiers sources et les limites sont détaillés dans `docs/kanban-preuves/`.

## 7. Comparaison avec les groupes 4 et 5

Le dossier de cadrage décrit le thème F6 du groupe 4 comme un service de notification séparé consommant une file, et le thème F10 du groupe 5 comme un point d'entrée sur une API existante. Le groupe 3 a retenu un port de notification et un adaptateur USSD appelant le même cœur métier.

Aucun rapport technique, dépôt ou compte rendu d'échange des groupes 4 et 5 n'a été fourni. Les avantages, difficultés et résultats comparés ne peuvent donc pas être affirmés. Les fiches préparatoires restent explicitement ouvertes dans `docs/comparaison-groupes.md`.

## 8. Limites connues

Le registre qualité signale notamment :
- canaux de notification simulés et absence de vérification du numéro par SMS ;
- sessions conservées en mémoire ;
- absence de HTTPS intégré et de pool de connexions ;
- QR physique, macOS, charge et recette utilisateur complète non testés.

Ces limites doivent être prises en compte avant tout déploiement réel.

## 9. Conclusion

Le dépôt contient l'application, les tests automatisés, le guide d'installation, le rapport qualité, les décisions d'architecture et les livrables documentaires de cadrage et de conception. La CI du commit de référence est réussie et les 82 tests rapportés par le responsable qualité sont passés.

La documentation est consolidée pour revue. Les seules conclusions que le groupe ne peut pas produire de manière autonome sans preuve supplémentaire concernent l'échange et la comparaison factuelle avec G4/G5, la validation de l'ADR-001 par l'encadrant et les essais physiques non réalisés.
