# État des livrables — FasoTontine

**Revue du dépôt :** 26/12/2026  
**Référence :** branche `docs/doriane-kanban-flux`, PR #4 vers `main`.

Ce document distingue les éléments présents dans le dossier personnel, les fichiers publiés sur GitHub et les preuves qui manquent. Il ne transforme pas une intention ou une mention du rapport de travail en validation.

## 1. Contribution déjà publiée avant cette mise à jour

Trois commits avaient déjà été publiés dans la branche :

1. `de56e837` — ajout de `docs/FluxKanban.java` ;
2. `d70560b4` — ajout de `docs/cartes.csv` ;
3. `1eefbe9c` — ajout de `docs/kanban.md`.

Ces trois commits sont conservés et ne sont pas recréés.

## 2. État du code source observé

Le dépôt contient des classes du domaine sous `src/domaine/modele`, `src/domaine/port` et `src/domaine/service`, des adaptateurs techniques sous `src/sortie`, deux classes d'assemblage sous `src/demarrage` et le schéma SQL sous `src/ressources/schema.sql`.

La revue de l'arborescence et des références du code relève les éléments suivants :

- `pom.xml` définit `demarrage.Main` comme classe principale, mais `src/demarrage/Main.java` n'est pas présent ;
- `src/entree` n'est pas présent dans l'arborescence examinée ;
- `Composition.java` référence notamment `CanalSimule`, `ServiceAuthentification` et `ServiceNotifications`, qui ne figurent pas dans les fichiers du dépôt examinés ;
- le répertoire `tests/`, déclaré dans `pom.xml`, n'est pas présent dans l'arborescence examinée.

En conséquence, la construction complète, le lancement de l'application et la suite de tests du produit ne peuvent pas être validés à partir de cet état du dépôt. Cette revue ne modifie pas les contributions de code des autres membres.

## 3. Outil Kanban

Le programme Java est présent et son lancement avec le CSV fourni ne permet pas de calculer des délais, car toutes les dates sont vides. Aucun lead time moyen, cycle time moyen ou diagramme de flux cumulé fondé sur des données réelles ne peut donc être communiqué.

Le dossier personnel demande de saisir les dates au moment où les cartes changent réellement de colonne et de conserver des captures datées. Aucune date ne doit être inventée ou reconstruite après coup.

## 4. Note de cadrage, cahier des charges et conception

Les documents de cadrage et de spécification sont publiés sous `docs/`. Les diagrammes UML et les maquettes sont conservés comme documents de conception. Ils décrivent la cible fonctionnelle ; les adaptateurs entrants représentés ne sont pas tous présents dans le code actuellement publié.

## 5. Rapport et résultats de tests

Le dossier personnel contient un rapport de travail qui mentionne un relevé du 24/12/2026 de 53 tests réussis sur 53. Toutefois, les fichiers de tests correspondants et les journaux d'exécution ne sont pas présents dans l'arborescence examinée. Ce chiffre est donc une information du rapport de travail, pas un résultat que le dépôt permet de reproduire ou de vérifier à cette date.

Le rapport de travail mentionne également des écrans web et USSD. La revue du dépôt ne retrouve pas les adaptateurs entrants correspondants. Ces passages ne doivent pas être présentés comme validés par le dépôt tant que le code et les preuves de recette ne sont pas publiés.

## 6. Fiches de comparaison — groupes 4 et 5

Le dossier identifie les thèmes de comparaison :
- groupe 4 : F6 notifications, approche microservices ;
- groupe 5 : F10 accès USSD, approche client-serveur mobile.

Il ne contient pas de dépôt, de documentation technique ou de compte rendu de discussion vérifiable de ces groupes. Les fiches comparatives ne peuvent donc pas être complétées sur les choix réels, les avantages et les difficultés de leurs architectures sans source supplémentaire. Les espaces non renseignés doivent rester ouverts plutôt que d'être remplis par supposition.

## 7. Informations restant à obtenir

- validation effective de l'ADR-001 par l'encadrant ;
- nom de l'encadrant et établissement, absents des champs du dossier ;
- dates réelles des cartes, captures du Kanban et comptes rendus de revue ;
- éléments techniques publics ou comptes rendus des groupes 4 et 5 ;
- classes et adaptateurs manquants, ainsi que les tests annoncés ;
- preuve de compilation et de recette sur une machine propre.


## 9. Vérification de l'outil de flux après correction

La mesure a été ajustée pour afficher « non calculable » au lieu d'une moyenne artificielle de 0,0 jour lorsqu'aucune carte ne possède les dates de début et de fin nécessaires.

Une copie locale reproduisant la version de la branche a été compilée avec le JDK 21 et exercée avec des données de test temporaires :
- une carte terminée sur six jours calendaires : lead time de 5 jours et cycle time de 3 jours ;
- une carte sans date : délais annoncés comme non calculables et aucun diagramme produit ;
- des dates en ordre chronologique incorrect : ligne rejetée avec un message d'erreur ;
- avec une carte datée : génération du SVG vérifiée dans le répertoire temporaire.

Ces données de test étaient artificielles et n'ont pas été ajoutées au CSV du projet. Elles vérifient le comportement du programme, pas les délais réels de l'équipe. La version cible du projet est Java 17 ; l'essai local a été fait avec Java 21.

## 10. Conclusion de la revue

Les documents de cadrage, de spécification, de conception et de suivi peuvent être publiés comme livrables documentaires. En revanche, le rapport global ne peut pas être qualifié de final ni l'application de fonctionnelle et testée tant que les absences relevées et les preuves manquantes ne sont pas résolues. La PR reste destinée à la revue finale de Yasser et n'est pas fusionnée.
