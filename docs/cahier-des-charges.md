# FasoTontine — Cahier des charges fonctionnel

**Version documentaire :** 1.0 — 26/12/2026  
**Périmètre :** groupe 3 — F1, F2, F3, F4, F6 et F10  
**Statut :** exigences issues du dossier de cadrage ; elles ne signifient pas que chaque fonction est déjà livrée.

## 1. Objet

Le système doit assister la gestion d'une tontine rotative, conserver les opérations et rendre visibles les cotisations, les retards, les tours et les versements. Le scénario de référence est Song-Taaba : 12 membres, 5 000 FCFA par semaine, 60 000 FCFA par cagnotte et 12 périodes.

## 2. Acteurs

- **Membre :** consulte sa situation, son calendrier, ses reçus et ses préférences de notification ; utilise le parcours USSD simulé.
- **Trésorier :** réalise les opérations de caisse autorisées, relance les retards et valide les versements.
- **Présidence :** administre la tontine et les membres, fixe l'ordre avant le démarrage du cycle et vérifie les reçus.
- **Services simulés :** paiement mobile et passerelle de messages ; aucune transaction ou notification externe réelle n'est effectuée.

## 3. Exigences fonctionnelles

### F1 — Tontines et membres
- Créer une tontine avec nom, montant, périodicité, capacité et date de début.
- Inscrire, modifier et désactiver un membre selon les droits et avant le début du cycle.
- Contrôler la capacité, l'unicité du numéro dans une tontine et l'unicité des rôles de présidence et de trésorerie.
- Permettre à un numéro de téléphone d'être associé à plusieurs tontines.

### F2 — Cotisations et pénalités
- Enregistrer une cotisation pour un membre et une période.
- Accepter les modes prévus dans le projet (espèces ou paiement mobile simulé) et contrôler les références lorsqu'elles sont utilisées.
- Afficher l'état de chaque période et les montants collectés.
- Calculer la pénalité prévue en cas de paiement tardif.
- Corriger une écriture sans modifier ni supprimer l'écriture initiale.

### F3 — Calendrier et versements
- Établir un ordre des bénéficiaires par tirage ou par choix de la présidence avant le début du cycle.
- Garantir qu'un membre actif figure une seule fois dans le cycle.
- Afficher le calendrier et l'état des versements.
- Bloquer le versement si une cotisation manque ou si la période a déjà été versée.

### F4 — Authentification et rôles
- Associer un compte à un numéro de téléphone et à un code PIN.
- Hacher le PIN ; limiter les tentatives incorrectes et appliquer le blocage défini.
- Vérifier les autorisations à chaque opération sensible.

### F6 — Notifications multicanal
- Produire des confirmations, rappels, alertes de retard et annonces de bénéficiaire.
- Enregistrer les messages dans une file et conserver leur statut.
- Prévoir des canaux simulés (SMS, WhatsApp et e-mail) et une possibilité de renvoi des échecs.

### F10 — Accès USSD simulé
- Fournir un menu textuel à choix numérotés.
- Permettre la consultation du solde, de l'échéance, du bénéficiaire, le paiement simulé et la consultation du dernier reçu.
- Réserver la vérification des reçus aux rôles autorisés.
- Ne pas présenter le parcours comme une connexion réelle à un opérateur télécom.

## 4. Règles de gestion

| ID | Exigence |
|---|---|
| RG01 | Un numéro de téléphone contient exactement 8 chiffres. |
| RG02 | Un numéro est unique dans une tontine ; une personne peut participer à plusieurs tontines. |
| RG03 | Le montant de cotisation est un entier strictement positif en FCFA. |
| RG04 | L'inscription est refusée si la tontine est complète ou si le cycle a commencé. |
| RG05 | Une seule cotisation valide est admise par membre et par période. |
| RG06 | Au-delà de 48 h après l'échéance, une pénalité de 10 % est appliquée (500 FCFA pour le scénario Song-Taaba). |
| RG07 | Chaque membre actif est bénéficiaire exactement une fois par cycle. |
| RG08 | La cagnotte est égale au montant de cotisation multiplié par le nombre de membres actifs ; elle n'est versée que si toutes les cotisations sont réglées. |
| RG09 | La présidence et le trésorier valident un versement ; seule la présidence modifie l'ordre avant le cycle. |
| RG10 | Une opération n'est jamais supprimée ou modifiée ; une erreur est compensée par une opération inverse signée et datée. |
| RG11 | Après trois PIN erronés, le compte est bloqué pendant 15 minutes. |

Interprétations de cadrage : le cycle commence à la date de début ou à la première opération ; l'échéance est à 12 h ; la pénalité constitue une dette distincte de la cagnotte ; une référence Mobile Money ne peut être réutilisée dans la même tontine ; une période déjà versée n'accepte plus de cotisation.

## 5. Exigences non fonctionnelles et techniques

- Java 17 est la cible documentée dans le `pom.xml`.
- PostgreSQL est la base de données prévue.
- L'architecture visée sépare le domaine, les ports et les adaptateurs.
- Les écritures financières et les traces importantes doivent être conservées.
- Les opérations sensibles doivent être contrôlées par rôle.
- Les dépendances et les tests doivent être vérifiés par une construction Maven reproductible.
- Les paiements et les notifications restent simulés dans le cadre pédagogique.

## 6. Critères d'acceptation

1. Une tontine ne dépasse pas sa capacité et refuse les numéros en doublon.
2. Une inscription ou modification interdite après démarrage du cycle est refusée.
3. Une cotisation en doublon est refusée.
4. Une pénalité est calculée selon le délai défini.
5. Un ordre de tours ne contient pas deux fois le même membre.
6. Un versement incomplet ou déjà réalisé est refusé.
7. Une correction conserve l'opération d'origine et crée une écriture inverse.
8. Un membre ne peut pas exécuter une action réservée à la présidence ou au trésorier.
9. Les messages simulés gardent leur état et peuvent être examinés.
10. Le parcours USSD simulé ne déclenche aucun paiement réel.
11. Le projet se construit et ses tests s'exécutent sur une machine propre avant d'être déclaré livrable.

## 7. Hors périmètre

Transactions Mobile Money réelles, envoi réel de SMS, application mobile native, traduction en langues nationales et fonctionnalités F5/F7/F8/F9/F11/F12 attribuées à d'autres groupes.

## 8. Réserve de validation

L'ADR-001 indique que le choix de Java à la place de Python reste à faire valider par l'encadrant. Aucune validation ne doit être considérée comme acquise tant qu'une trace vérifiable n'est pas ajoutée. L'état réel de l'implémentation et les limites constatées sont consignés dans [l'état des livrables](rapport/etat-des-livrables.md).


**Actualisation du 28 décembre 2026 :** le chef de projet confirme avoir obtenu l'autorisation de l'enseignant concernant Java (ADR-001). Une preuve écrite n'a pas été jointe ; les réserves précédentes relatives à l'accord sont donc levées sur déclaration du chef de projet, sous réserve de conservation de la preuve.
