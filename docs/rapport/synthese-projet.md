# Rapport de synthèse — FasoTontine, groupe 3

**Version documentaire : 28 décembre 2026**  
**Dépôt :** https://github.com/sionetottayassersoufiane-prog/Faso-Tontine  
**Tableau de suivi :** https://trello.com/b/jbwMaKao/faso-tontine  
**PR documentaire :** https://github.com/sionetottayassersoufiane-prog/Faso-Tontine/pull/5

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

Les contributions applicatives et les tests correspondants sont présents sur `main`. La PR #5 porte les livrables documentaires de cette contribution ; elle a été fusionnée sur main le 28 décembre, commit b4e3ca15c7f683c0b71c0e9b85e05cdc1ca3cd7d, après réussite des jobs Linux et Windows du run 52292514946.

## 4. Architecture et réalisation

Le projet est structuré en Java 17 avec Maven et PostgreSQL. Le cœur métier est séparé des adaptateurs entrants (pages web, API REST, USSD) et sortants (JDBC, paiement simulé, notifications, PDF et QR).

Les services présents dans le dépôt couvrent la gestion des tontines, cotisations, tours, notifications et reçus. Le schéma PostgreSQL conserve les opérations, messages, tours et vérifications. Les décisions d'architecture sont consignées dans `docs/decisions.md`.

L'ADR-001 documente l'écart au cadre initial Python/Flask/SQLAlchemy au profit de Java 17, du serveur HTTP du JDK et de JDBC. Le chef de projet confirme le 28/12/2026 que l'enseignant a autorisé Java. La pièce justificative écrite n'est pas jointe au dépôt ; le statut est donc confirmé sur déclaration du chef de projet.

## 5. Tests et qualité

Le rapport de Cédric publié sur `main` documente **82 tests réussis, 0 ignoré, 0 échec et 0 erreur**. Les tests couvrent les règles métier, notifications F6, menu USSD F10, reçus et QR FasoVerify, architecture, scénario Song-Taaba avec PostgreSQL et pages web.

Le commit de référence actuel de `main` (`5d8f9d402b45dcc908a9cb6befd20c333e8d5f37`) dispose d'une exécution GitHub Actions terminée avec succès (run 52386852908). Le rapport qualité décrit également les exécutions Linux et Windows et les contrôles PDF/QR réactivés.

La PR documentaire #5 a été fusionnée le 28/12/2026 (commit de fusion `b4e3ca15c7f683c0b71c0e9b85e05cdc1ca3cd7d`), après réussite des jobs Linux et Windows (run 52292514946). Elle valide le workflow associé à la PR, mais ne doit pas être confondue avec une nouvelle exécution des 82 tests applicatifs.

Ces résultats automatisés ne remplacent pas les essais physiques encore listés dans le registre qualité : QR photographié avec un téléphone, recette complète sur poste utilisateur, macOS et montée en charge.

## 6. Suivi Kanban

Le journal Trello disponible contient 89 événements (32 créations et 57 déplacements) à la date du 28 décembre 2026 à 09:13:21 UTC.

- Lead time moyen : **70,08 h (2,92 jours) sur 12 cartes terminées**.
- Cycle time strict : **non calculable**, aucun passage « En cours » enregistré pour les cartes terminées.
- Délai de première phase active observée à « Terminé » : **62,36 h (2,60 jours) sur 7 cartes**, indicateur de remplacement et non temps de travail effectif.

Le journal ne commence que le 25 décembre. Les 12 clôtures sont intervenues dans une seule mise à jour le 28 décembre. Les vues historiques sont des reconstitutions à partir du journal, pas des captures natives de Trello. Les fichiers sources et les limites sont détaillés dans `docs/kanban-preuves/`.

## 7. Comparaison avec les groupes 4 et 5

Le dossier de cadrage décrit le thème F6 du groupe 4 comme un service de notification séparé consommant une file, et le thème F10 du groupe 5 comme un point d'entrée sur une API existante. Le groupe 3 a retenu un port de notification et un adaptateur USSD appelant le même cœur métier.

Aucun rapport technique, dépôt ou compte rendu d'échange des groupes 4 et 5 n'a été fourni. Les avantages, difficultés et résultats comparés ne peuvent donc pas être affirmés. Les fiches préparatoires restent disponibles dans `docs/comparaison-groupes.md`. Les comparaisons sont mises de côté par décision du groupe ; elles ne sont pas réalisées et ne sont pas présentées comme une analyse achevée.

## 8. Limites connues

Le registre qualité signale notamment :
- canaux de notification simulés et absence de vérification du numéro par SMS ;
- sessions conservées en mémoire ;
- absence de HTTPS intégré et de pool de connexions ;
- QR physique, macOS, charge et recette utilisateur complète non testés.

Ces limites doivent être prises en compte avant tout déploiement réel.

## 9. Conclusion

Le dépôt contient l'application, les tests automatisés, le guide d'installation, le rapport qualité, les décisions d'architecture et les livrables documentaires de cadrage et de conception. La CI du commit de référence est réussie et les 82 tests rapportés par le responsable qualité sont passés. La vérification automatique de la PR #5 est également réussie.

La documentation est consolidée et la PR #5 est fusionnée. Les actions externes restantes sont les essais physiques (QR avec un téléphone, recette sur poste neuf, macOS et charge si exigés) et la remise officielle avec conservation de la preuve. La comparaison G4/G5 est mise de côté par décision du groupe.


**Actualisation du 28 décembre 2026 :** l'autorisation de Java est confirmée par le chef de projet. La pièce écrite n'a pas été fournie ; aucune preuve documentaire de cet accord n'est ajoutée.
