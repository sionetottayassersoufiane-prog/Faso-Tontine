# Conception — UML et maquettes

Les fichiers PlantUML de ce dossier décrivent la conception cible du groupe 3 :

- `architecture.puml` : séparation des adaptateurs entrants, du cœur et des adaptateurs sortants ;
- `cas-utilisation.puml` : acteurs et cas d'utilisation ;
- `classes.puml` : principales entités du domaine ;
- `donnees.puml` : modèle relationnel ;
- `sequence-cotisation.puml` et `sequence-versement.puml` : scénarios de cotisation et de versement.

Les maquettes textuelles des écrans sont dans [maquettes.md](maquettes.md).

**Attention :** ces diagrammes proviennent du dossier de conception personnel. Ils expriment la cible fonctionnelle et ne prouvent pas que tous les adaptateurs dessinés sont présents dans le dépôt. La revue du 26/12/2026 constate notamment l'absence de `src/entree` et de plusieurs classes référencées par l'assemblage. Il faut donc les lire comme des documents de conception à rapprocher de l'implémentation, pas comme une photographie complète du logiciel exécutable.

Les sources `.puml` sont conservées pour permettre les corrections et la génération ultérieure des rendus.
