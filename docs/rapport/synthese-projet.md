# Rapport de synthèse — FasoTontine, groupe 3

**Actualisé : 28 décembre 2026**  
**Dépôt :** https://github.com/sionetottayassersoufiane-prog/Faso-Tontine  
**Branche de référence :** `main`

## 1. Contexte

FasoTontine est un projet pédagogique de gestion d'une tontine rotative, illustré par le scénario Song-Taaba : 12 membres, une cotisation hebdomadaire de 5 000 FCFA et une cagnotte de 60 000 FCFA versée à tour de rôle.

## 2. Périmètre

Le projet couvre la gestion des tontines, membres et rôles, les cotisations, pénalités et corrections, le calendrier des tours et versements, l'authentification, les notifications simulées, l'accès USSD simulé, ainsi que les reçus PDF et QR vérifiables.

Les paiements externes et notifications réelles ne sont pas activés. Le logiciel reste un prototype pédagogique et ne doit pas être présenté comme une plateforme financière prête pour la production.

## 3. Organisation et contributions

Les contributions applicatives et qualité des quatre membres sont intégrées à `main`. La clôture documentaire ne recommence pas le développement et ne remplace pas les contributions existantes.

## 4. Architecture et décision Java

Le projet utilise Java 17, Maven et PostgreSQL avec une architecture séparant le cœur métier des adaptateurs entrants et sortants. L'ADR-001 documente le choix de Java à la place de Python/Flask/SQLAlchemy.

L'accord de l'enseignant pour Java est confirmé par le chef de projet. La pièce écrite n'a pas été fournie au dépôt ; aucune preuve écrite n'est inventée.

## 5. Qualité et CI

Le rapport qualité de Cédric documente 82 tests réussis, 0 ignoré, 0 échec et 0 erreur. Le commit actuel contrôlé de `main` est `3eca9f27bc6895991ec4588d2222fdb5b0a337aa`, dont le workflow GitHub Actions est terminé avec succès : [run 52397504086](https://github.com/sionetottayassersoufiane-prog/Faso-Tontine/actions/runs/52397504086).

La réussite de la CI ne vaut pas recette physique. Le QR avec un vrai téléphone, la recette sur poste neuf, les essais macOS et la montée en charge ne sont pas attestés dans les éléments disponibles.

## 6. Kanban

L'instantané historique du 28/12/2026 à 09:13:21 UTC indique 89 événements, dont 12 cartes terminées :
- lead time moyen : 70,08 h (2,92 jours) sur 12 cartes ;
- cycle time strict : non calculable ;
- délai entre première phase active observée et « Terminé » : 62,36 h (2,60 jours) sur 7 cartes, indicateur de remplacement.

Cet instantané n'est pas une lecture actuelle des 32 cartes Trello. Les vues historiques reconstituées ne sont pas des captures natives. Le contrôle direct des 32 cartes reste à faire.

## 7. Comparaisons

La fiche de comparaison et la coévaluation sont laissées de côté conformément à la consigne du professeur. Elles ne sont pas déclarées réalisées et ne sont pas à produire pour cette clôture.

## 8. État de publication

Les documents textuels et les sources PlantUML sont présents dans `docs/`. Les PDF, le PowerPoint et les images de rendu du dossier de clôture ne sont pas tous publiés en tant que fichiers binaires dans GitHub à la date de cette actualisation.

## 9. Conclusion

Le projet applicatif existant est conservé, les 82 tests sont documentés par le responsable qualité et la CI du commit actuel est réussie. Restent à confirmer : publication des binaires, vérification des 32 cartes Trello en direct, essais physiques et remise officielle avec preuve.