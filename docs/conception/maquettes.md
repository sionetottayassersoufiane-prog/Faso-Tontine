# Maquettes et écrans — FasoTontine

Le dossier de livrables du groupe contient des vues web (ordinateur) et mobile. Cette page décrit leur périmètre fonctionnel et sert de légende aux captures conservées dans l'archive `FasoTontine_G03_Livrables.zip`.

## Parcours d'accès

- **Connexion / première connexion** : saisie du numéro et du code PIN, avec choix initial du PIN selon le parcours.
- **Vue d'ensemble** : état général de la tontine, période, échéance et cagnotte.
- **Mes tontines / Mon espace** : sélection de la tontine, profil, canal de notification et informations personnelles.

## Gestion de la tontine

- **Membres** : recherche, inscription, modification et désactivation selon les règles de gestion.
- **Cotisations** : état par membre et période, encaissement, référence, pénalité et relance des impayés.
- **Calendrier** : bénéficiaires, ordre de passage et versement de la cagnotte.
- **Opérations** : journal des mouvements et corrections par écriture inverse.

## Notifications et justificatifs

- **Messages / notifications** : file d'attente, statut, canal utilisé et renvoi d'un message en échec.
- **Mes reçus** : liste des reçus et téléchargement du PDF A5.
- **Vérifier un paiement** : saisie d'un code ou import d'une image QR ; la réponse est recalculée depuis les opérations enregistrées.

## Accès USSD simulé

Le menu USSD propose la consultation du solde, de l'échéance, du prochain bénéficiaire, le paiement simulé et le dernier reçu. La présidence dispose d'une fonction de vérification de reçu. Le parcours reste une simulation pédagogique et ne se connecte pas à un opérateur télécom.

## Inventaire des vues dans l'archive

Les fichiers suivants sont présents dans le dossier de livrables, mais ne sont pas tous publiés individuellement dans ce dépôt :

- mobile : `mobile_connexion.png`, `mobile_apercu.png`, `mobile_membres.png`, `mobile_cotisations.png`, `mobile_calendrier.png`, `mobile_operations.png`, `mobile_notifications.png`, `mobile_ussd.png`, `mobile_verification.png`, `mobile_moi.png`, `mobile_moi-recus.png` ;
- bureau : `bureau_apercu.png`, `bureau_connexion.png`, `bureau_membres.png`, `bureau_cotisations.png`, `bureau_calendrier.png`, `bureau_operations.png`, `bureau_notifications.png`, `bureau_ussd.png`, `bureau_verification.png`, `bureau_moi.png`, `bureau_moi-recus.png`.

Les images sont des captures du produit exécuté selon le rapport remis ; elles ne doivent pas être confondues avec les vues Trello reconstituées. Le rapport de synthèse présente les limites de validation manuelle restantes.
