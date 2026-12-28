# FasoTontine — Note de cadrage

**Groupe :** 3  
**Scénario de référence :** tontine Song-Taaba  
**Dépôt :** https://github.com/sionetottayassersoufiane-prog/Faso-Tontine  
**Tableau Kanban :** https://trello.com/b/jbwMaKao/faso-tontine

## 1. Contexte et besoin

Le scénario de cadrage décrit la tontine Song-Taaba, présidée par Mme Awa Ouédraogo : 12 membres versent chacun 5 000 FCFA chaque samedi. Le bénéficiaire reçoit une cagnotte de 60 000 FCFA à tour de rôle, sur un cycle de 12 semaines.

Le suivi sur cahier expose le groupe à des désaccords sur les paiements, à un suivi insuffisant des retards, à des changements d'ordre sans historique et au transport d'espèces. Le réseau peut être intermittent et certains membres disposent seulement d'un téléphone basique.

Le besoin principal est de rendre la gestion compréhensible et traçable par les membres.

## 2. Objectifs

- centraliser les informations de la tontine et de ses membres ;
- suivre les cotisations, les retards et les pénalités ;
- rendre visible l'ordre des bénéficiaires et l'état des versements ;
- conserver un historique des opérations et des corrections ;
- permettre un accès adapté à un téléphone simple par un parcours USSD simulé ;
- conserver une trace des notifications, sans envoyer de SMS ou de paiement réel dans le cadre du projet.

## 3. Périmètre

| Inclus dans le périmètre du groupe 3 | Hors périmètre |
|---|---|
| F1 — Tontines et membres | Transactions Mobile Money réelles |
| F2 — Cotisations et pénalités | SMS réels et fournisseurs externes réels |
| F3 — Calendrier des tours et versements | Application mobile native |
| F4 — Authentification et rôles | F5, F7, F8, F9, F11 et F12 attribuées à d'autres groupes |
| F6 — Notifications multicanal simulées | Traduction en langues nationales |
| F10 — Accès USSD simulé | Exploitation en production |

## 4. Acteurs et responsabilités d'équipe

| Membre | Responsabilité déclarée |
|---|---|
| SIONE Totta Yasser Soufiane | Architecture, développement du domaine, cotisations, tours et persistance |
| AKPO Okaté Nandja | Développement des adaptateurs applicatifs, authentification, notifications et USSD |
| KOARA Doriane | Coordination Kanban, note de cadrage, documentation, comptes rendus et secrétariat |
| KABORE Kiswendsida Cédric | Qualité, plan de tests, essais et recette |

Ces responsabilités reprennent le dossier personnel de répartition ; elles ne constituent pas à elles seules une preuve d'exécution ou de validation individuelle de chaque tâche.

## 5. Méthode et jalons

Le groupe a retenu un flux Kanban sans sprints, avec six colonnes : À faire, Analyse, En cours, Revue, Test et Terminé. Les limites annoncées sont de deux cartes en cours et deux cartes en revue. Une revue de flux de 15 minutes est prévue à chaque séance.

La période déclarée du projet est du 19 au 28 décembre 2026, avec une clôture interne cible le 28 décembre. La remise initialement prévue au 10 janvier 2027 reste une référence distincte ; aucune remise officielle n'est attestée. Les dates réelles de passage des cartes doivent être consignées au moment du déplacement, sans reconstitution a posteriori.

## 6. Contraintes et risques

- **Écart de langage :** le cadre initial mentionne Python/Flask/SQLAlchemy, alors que le groupe a retenu Java 17/JDBC/JUnit. L'ADR-001 documente cet écart et reste à faire valider par l'encadrant.
- **Réseau intermittent et téléphones simples :** prévoir un parcours USSD simulé et ne pas dépendre d'un smartphone.
- **Opérations financières concurrentes :** sérialiser les écritures par tontine.
- **Traçabilité :** ne pas supprimer une opération ; la corriger par une écriture inverse datée et attribuée.
- **Livraison :** vérifier la construction et les tests sur une installation reproductible avant de déclarer l'application exécutable.

## 7. Principes de gestion

1. Les opérations financières sont conservées dans un journal.
2. Une correction est une nouvelle écriture liée à l'opération d'origine.
3. Les rôles contrôlent les actions autorisées.
4. Les notifications et paiements externes restent simulés.
5. Les indicateurs Kanban reposent exclusivement sur les dates réellement observées.

## 8. État documentaire

Cette note formalise le cadrage présent dans le dossier de répartition. La présence de cette note ne vaut ni validation de l'encadrant, ni preuve que toutes les fonctionnalités prévues sont déjà intégrées dans l'application. Voir [l'état des livrables](rapport/etat-des-livrables.md) pour la vérification du dépôt.


**Actualisation du 28 décembre 2026 :** le chef de projet confirme avoir obtenu l'autorisation de l'enseignant concernant Java (ADR-001). Une preuve écrite n'a pas été jointe ; les réserves précédentes relatives à l'accord sont donc levées sur déclaration du chef de projet, sous réserve de conservation de la preuve.
