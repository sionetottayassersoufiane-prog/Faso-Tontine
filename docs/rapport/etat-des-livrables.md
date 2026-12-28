# État des livrables — FasoTontine, groupe 3

**Revue documentaire : 28/12/2026**  
**Dépôt :** https://github.com/sionetottayassersoufiane-prog/Faso-Tontine  
**PR de documentation :** https://github.com/sionetottayassersoufiane-prog/Faso-Tontine/pull/5

## 1. État du code et intégration des membres

La branche `main` examinée lors de cette revue contient désormais :
- le point d'entrée `src/demarrage/Main.java` et l'assemblage `Composition.java` / `Services.java` ;
- les adaptateurs entrants sous `src/entree` (pages web, API REST, menu USSD) ;
- les services métier, d'authentification, de cotisations, de notifications, de reçus, de tontines et de tours ;
- les adaptateurs de sortie JDBC et techniques sous `src/sortie` ;
- le schéma PostgreSQL et les ressources ;
- les tests unitaires et d'intégration sous `tests/` ;
- les scripts de lancement et de tests pour Windows et Linux.

Les contributions applicatives déjà intégrées sur `main` sont conservées. La PR #5 porte uniquement les livrables documentaires listés dans sa description ; elle ne remplace pas le travail applicatif des autres membres.

## 2. Construction et tests automatisés

Le rapport qualité de Cédric, publié dans `docs/qualite/rapport-cedric.md`, documente **82 tests réussis, 0 ignoré, 0 échec et 0 erreur**. Il détaille les suites métier, notifications, USSD, reçus/QR, architecture, scénario PostgreSQL et pages web. Les contrôles PDF/QR auparavant ignorés ont été réactivés et passent sur Linux et Windows selon ce rapport.

Le commit de `main` examiné lors de la mise à jour (`f94149ec0ed9f97535421cd0d38765aa501ea22e`) dispose d'une exécution GitHub Actions terminée avec la conclusion `success` (run 52273074286).

La PR documentaire #5 a également sa propre vérification GitHub Actions terminée avec succès : run **52291547863**. Cette vérification confirme la réussite du workflow associé à la PR ; elle ne constitue pas une nouvelle exécution indépendante des 82 tests applicatifs.

## 3. Documentation de cadrage et de conception

Les livrables documentaires de cette contribution sont présents dans `docs/` :
- note de cadrage et cahier des charges ;
- diagrammes de cas d'utilisation, classes, données, architecture hexagonale et séquences ;
- description des maquettes fonctionnelles ;
- suivi Kanban, fiches de comparaison et rapport de synthèse.

Les diagrammes expriment le modèle fonctionnel et technique du projet et doivent être relus avec le code. Les vues du tableau Kanban sont identifiées comme des reconstitutions à partir du journal, et non comme des captures natives de Trello.

## 4. Indicateurs Kanban

Les événements Trello publiés dans `docs/kanban-preuves/` permettent de rapporter :
- lead time moyen : **70,08 heures (2,92 jours) sur 12 cartes terminées** ;
- cycle time strict : **non calculable**, faute de passage « En cours » enregistré pour les cartes terminées ;
- délai entre première phase active observée et « Terminé » : **62,36 heures (2,60 jours) sur 7 cartes**, indicateur de remplacement incluant attente et réouvertures.

Le journal commence le 25 décembre et les 12 clôtures ont été enregistrées dans une seule mise à jour le 28 décembre. Ces indicateurs décrivent l'historique disponible du tableau ; ils ne mesurent pas le temps de travail effectif. Les vues sont des reconstitutions, pas des captures natives.

## 5. Tests et limites restantes

La réussite des tests automatisés et de la CI ne clôt pas les essais manuels suivants :
- lecture d'un QR code photographié avec un vrai téléphone ;
- recette utilisateur complète sur une machine physique neuve ;
- essais macOS et montée en charge.

Le registre détaillé est dans `docs/qualite/anomalies-et-limites.md` sur `main`. Les limites techniques signalées incluent les notifications simulées, l'absence de HTTPS intégré, les sessions conservées en mémoire et l'absence de vérification du numéro par SMS. Le projet reste un prototype pédagogique et ne doit pas être présenté comme un service financier prêt pour la production.

## 6. Comparaison avec les groupes 4 et 5

Le dossier de cadrage décrit les thèmes et grandes approches à comparer, mais aucun compte rendu d'échange ni document technique produit par les groupes 4 et 5 n'a été fourni pour cette revue. Les fiches préparatoires sont publiées dans `docs/comparaison-groupes.md`. Les comparaisons sont mises de côté sur décision du groupe ; aucune dispense de l'encadrant n'est attestée.

## 7. Validation de l'architecture et remise

L'ADR-001 (« Java au lieu de Python, Flask et SQLAlchemy ») reste explicitement au statut « à faire valider par l'encadrant » dans `docs/decisions.md`. Aucun nom d'encadrant ni établissement n'est renseigné dans les éléments consultés. Aucune validation n'est présumée.

La remise officielle au professeur et la recette manuelle finale ne sont pas réalisées par cette PR. Elles doivent être effectuées par l'équipe selon le processus pédagogique.

## 8. Conclusion

Le dépôt `main` contient le code applicatif, les tests automatisés, la documentation technique et les éléments de suivi. Le rapport qualité documente 82 tests réussis et la CI du commit de référence est réussie. La vérification automatisée de la PR #5 est également terminée avec succès.

La PR #5 a été fusionnée sur main le 28 décembre, commit b4e3ca15c7f683c0b71c0e9b85e05cdc1ca3cd7d, après une CI réussie sur Linux et Windows (run 52292514946). Les points qui dépendent encore d'informations ou d'actions externes sont : l'échange factuel avec G4 et G5, la validation de l'ADR-001 par l'encadrant, les essais physiques et la remise officielle.


**Actualisation du 28 décembre 2026 :** le chef de projet confirme avoir obtenu l'autorisation de l'enseignant concernant Java (ADR-001). Une preuve écrite n'a pas été jointe ; les réserves précédentes relatives à l'accord sont donc levées sur déclaration du chef de projet, sous réserve de conservation de la preuve.
