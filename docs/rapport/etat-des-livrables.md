# État des livrables — FasoTontine, groupe 3

**Revue documentaire : 28/12/2026**  
**Dépôt :** https://github.com/sionetottayassersoufiane-prog/Faso-Tontine  
**PR de documentation :** https://github.com/sionetottayassersoufiane-prog/Faso-Tontine/pull/4

## 1. État du code et intégration des membres

La branche `main` a évolué depuis la première revue documentaire. L'arborescence actuelle contient désormais :

- le point d'entrée `src/demarrage/Main.java` et l'assemblage `Composition.java` / `Services.java` ;
- les adaptateurs entrants sous `src/entree` (pages web, API REST, menu USSD) ;
- les services d'authentification, de cotisations, de notifications, de reçus, de tontines et de tours ;
- les adaptateurs de sortie JDBC et techniques sous `src/sortie` ;
- le schéma PostgreSQL et les ressources ;
- les tests unitaires et d'intégration sous `tests/` ;
- les scripts de lancement et de tests pour Windows et Linux.

Les contributions de Yasser, Nandja et Cédric sont déjà présentes sur `main`. Cette PR documentaire ne les réécrit pas et les conserve par intégration de l'état actuel de `main`.

## 2. Construction et tests automatisés

Le rapport qualité de Cédric documente **82 tests réussis, 0 ignoré, 0 échec et 0 erreur**, incluant les tests métier, notifications, USSD, FasoVerify, architecture, scénario PostgreSQL et pages web. Il précise que les tests PDF/QR auparavant ignorés ont été réactivés et passent sur Linux et Windows.

Le commit de `main` examiné lors de cette mise à jour (`f94149ec0ed9f97535421cd0d38765aa501ea22e`) dispose également d'une exécution GitHub Actions terminée avec la conclusion `success` (run 52273074286). Cela confirme le statut de la CI sur ce commit ; ce constat ne remplace pas une recette physique.

## 3. Documentation de cadrage et de conception

Les livrables documentaires de cette contribution sont présents dans `docs/` :
- note de cadrage et cahier des charges ;
- diagrammes de cas d'utilisation, classes, données, architecture hexagonale et séquences ;
- maquettes fonctionnelles ;
- suivi Kanban, fiches de comparaison et rapport de synthèse.

Les diagrammes expriment le modèle fonctionnel et technique du projet. Ils doivent rester cohérents avec les classes et services effectivement présents dans le code. Les captures d'écran du dossier personnel ne sont pas assimilées à des captures natives de l'outil Trello.

## 4. Indicateurs Kanban

Les événements Trello publiés dans `docs/kanban-preuves/` permettent de rapporter :
- lead time moyen : **70,08 heures (2,92 jours) sur 12 cartes** ;
- cycle time strict : **non calculable**, faute de passage « En cours » enregistré pour les 12 cartes terminées ;
- délai entre première phase active observée et « Terminé » : **62,36 heures (2,60 jours) sur 7 cartes**, indicateur de remplacement incluant attente et réouvertures.

Le journal commence le 25 décembre et les 12 cartes ont été déplacées vers « Terminé » dans une seule mise à jour le 28 décembre. Les indicateurs décrivent donc le tableau et ne mesurent pas le temps de travail effectif. Les vues sont explicitement des reconstitutions, pas des captures natives.

## 5. Tests et limites restantes

La réussite des tests automatisés et de la CI ne clôt pas les essais manuels suivants :
- lecture d'un QR code photographié avec un vrai téléphone ;
- recette utilisateur complète sur une machine physique neuve ;
- essais macOS et montée en charge.

Le registre détaillé est dans `docs/qualite/anomalies-et-limites.md`.

Les limites techniques déclarées dans le rapport qualité incluent les notifications simulées, l'absence de HTTPS intégré, les sessions conservées en mémoire et l'absence de vérification du numéro par SMS. Le projet est un prototype pédagogique, pas un service financier prêt pour la production.

## 6. Comparaison avec les groupes 4 et 5

Le dossier indique les thèmes et grandes approches à comparer, mais aucun compte rendu d'échange ni document source des groupes 4 et 5 n'a été fourni. Les fiches préparatoires sont publiées dans `docs/comparaison-groupes.md`. Les conclusions comparatives restent à compléter avec des informations confirmées par les groupes concernés.

## 7. Validation de l'architecture et remise

L'ADR-001 (« Java au lieu de Python, Flask et SQLAlchemy ») reste explicitement au statut « à faire valider par l'encadrant » dans `docs/decisions.md`. Aucun nom d'encadrant ni établissement n'est renseigné dans les éléments remis. Aucune validation n'est présumée.

La remise officielle au professeur et la recette manuelle finale ne sont pas réalisées par cette PR. Elles doivent être effectuées par l'équipe selon le processus pédagogique.

## 8. Conclusion

Le dépôt contient désormais le code applicatif, les tests automatisés, la documentation technique et les éléments de suivi. La CI du commit examiné est réussie et le rapport qualité détaille les 82 tests passés.

Les livrables documentaires de cette PR peuvent être relus par Yasser. Les points qui restent réellement dépendants d'informations ou d'actions externes sont : l'échange factuel avec G4 et G5, la validation de l'ADR-001 par l'encadrant, les essais physiques et la remise officielle.
