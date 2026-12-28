# Maquettes fonctionnelles

Ces maquettes reprennent les écrans proposés dans le dossier de conception. Elles sont des prototypes fonctionnels décrits, pas une preuve de présence des pages dans la version du dépôt examinée.

## 1. Suivi des cotisations

```text
┌──────────────────────────────────────┐
│             COTISATIONS              │
├──────────────────────────────────────┤
│ Période 2                 [Afficher] │
│ Collecté : ... FCFA       Attendu : ...│
├──────────────────────────────────────┤
│ Awa                         Payé     │
│ Salif                       En retard│
├──────────────────────────────────────┤
│ Mode de paiement : [___________]     │
│ Référence :       [___________]      │
│                         [Encaisser]  │
└──────────────────────────────────────┘
```

L'écran met en avant la période, le montant collecté et le statut des membres avant le formulaire d'encaissement.

## 2. Calendrier des bénéficiaires

```text
┌──────────────────────────────────────┐
│              CALENDRIER              │
├──────────────────────────────────────┤
│ Période 1 — Bénéficiaire       Versé │
│ Période 2 — Bénéficiaire      Verser │
│ Période 3 — Bénéficiaire      Verser │
├──────────────────────────────────────┤
│ Historique de l'ordre                 │
│                         [Tirer au sort]│
└──────────────────────────────────────┘
```

L'écran permet de consulter les bénéficiaires et de distinguer les périodes déjà versées.

## 3. Menu USSD simulé

```text
┌──────────────────────────────────────┐
│              SONG-TAABA              │
├──────────────────────────────────────┤
│ 1. Mon solde                         │
│ 2. Prochaine échéance                │
│ 3. Prochain bénéficiaire             │
│ 4. Payer                             │
│ 5. Mon dernier reçu                  │
│ 6. Vérifier un reçu (présidence)     │
├──────────────────────────────────────┤
│ Saisie : [__]                [Envoyer]│
└──────────────────────────────────────┘
```

Le menu utilise des choix numérotés et reste simulé dans le projet.

## 4. Limite de validation

Les captures d'écran présentes dans le dossier personnel ne sont pas incluses ici comme preuve d'une interface actuellement exécutable : le dépôt source examiné ne contient pas encore les adaptateurs entrants. Les maquettes devront être comparées aux pages réellement livrées après leur intégration.
