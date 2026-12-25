# Registre des anomalies et limites — FasoTontine

**Mise à jour : 26 décembre 2026**  
**Responsable qualité :** Cédric Kaboré

Ce registre distingue les risques signalés dans le rapport initial, les anomalies reproduites et les vérifications qui restent à effectuer. Un contrôle automatisé sur runner CI ne vaut pas recette physique.

| ID | Point à suivre | Nature | État vérifié | Action attendue |
|---|---|---|---|---|
| Q-01 | Pas de vérification du numéro par SMS lors de la création du compte ; les notifications sont simulées. | Risque fonctionnel/sécurité | Signalé dans le rapport fourni, non retesté dans cette contribution | Définir un parcours de vérification du numéro avant usage réel. |
| Q-02 | Première création d'un compte sans PIN initial : risque qu'une personne connaissant le numéro réserve le compte avant son titulaire. | Risque sécurité | Signalé dans le rapport fourni, non retesté dans cette contribution | Exiger une preuve de possession du numéro ou un mécanisme d'activation contrôlé. |
| Q-03 | Sessions conservées en mémoire. | Limite technique | Signalée, non retestée spécifiquement | Évaluer persistance, expiration et comportement en redémarrage. |
| Q-04 | HTTPS non intégré dans la configuration fournie. | Limite sécurité/déploiement | Signalée, non retestée spécifiquement | Déployer derrière un reverse proxy TLS avant exposition réseau. |
| Q-05 | Pas de pool de connexions PostgreSQL. | Limite technique | Signalée, non retestée spécifiquement | Évaluer l'ajout d'un pool et les limites de connexions. |
| Q-06 | Parcours USSD multi-tontines avec un écran supplémentaire de sélection. | Comportement UX connu | Signalé ; les tests USSD automatisés du lot passent, mais l'ergonomie opérateur n'a pas fait l'objet d'une recette réelle | Vérifier la longueur des réponses et la cohérence de la session sur un opérateur réel. |
| Q-07 | Recette sur une machine Windows physique neuve. | Recette manuelle manquante | Les scripts `test.bat` et `lancer.bat` ont réussi sur un runner Windows GitHub Actions ; recette physique non réalisée | Exécuter le guide sur un poste Windows neuf et consigner les éventuels blocages. |
| Q-08 | Démarrage Docker/PostgreSQL et tests d'intégration. | Vérification d'intégration | Validés en CI Linux : Docker Compose, base dédiée, `test.sh`, scénario PostgreSQL ; Windows `test.bat` réussi avec PostgreSQL 17 préinstallé | Une recette manuelle sur poste utilisateur reste souhaitable. |
| Q-09 | QR de reçu photographié et relu avec un vrai téléphone. | Recette manuelle manquante | Non réalisé ; les tests PDF/QR automatisés et le téléversement de l'image générée depuis le PDF passent | Générer un reçu, photographier le QR avec un téléphone et importer/lire la photo lors d'une recette physique. |
| Q-10 | Montée en charge et macOS. | Limite de validation | Non testés | Définir un protocole de charge et exécuter la recette sur macOS. |
| Q-11 | Le générateur PDF charge `/polices/DejaVuSans.ttf` et `/polices/DejaVuSans-Bold.ttf`. | Anomalie de ressource dans `src/sortie/PdfRecu.java` | **Résolue sur la branche de la PR #3** : les deux fichiers de police ont été copiés depuis `main` sans doublon ; les deux tests PDF/QR ont été réactivés et passent sous Linux et Windows. | Aucune action corrective restante pour Q-11. Conserver les deux tests actifs afin d'éviter une régression. |

## Résultats des tests automatisés

- Le ZIP personnel contient exactement 53 annotations `@Test` dans huit classes, ainsi que deux classes d'assistance. Le total est : 1 + 2 + 8 + 6 + 7 + 5 + 23 + 1 = 53. La 23e méthode de `ReglesDeGestionTest.java` est `unMembreNeVoitPasLesNumerosDesAutres`.
- Un test QR autonome supplémentaire a été ajouté ; les classes issues du ZIP comptent donc 54 méthodes de test après cet ajout.
- Trois tests personnels RG01 sont également présents.
- La branche comporte 25 tests préexistants de l'équipe (authentification/autorisations, sécurité HTML et service de notifications).
- La dernière exécution GitHub Actions vérifiée, run **51852114832**, s'est terminée avec succès sur Linux et Windows : **82 tests, 82 réussis, 0 ignoré, 0 échec et 0 erreur**.
- Les deux tests précédemment ignorés sont maintenant actifs et réussis : `FasoVerifyTest.lePdfEstUnA5DontLeQrSeRelit` et `PagesWebIT.unRecuSeTelechargeEtSeVerifieParImage`.
- Le scénario d'intégration Song-Taaba avec PostgreSQL a réussi. Les scripts Linux et Windows ont également démarré l'application et obtenu HTTP 200 sur `/connexion`.

## Règle de clôture

Un point ne passe à « corrigé » ou « validé » qu'après une reproduction documentée, un correctif intégré dans la branche concernée et une nouvelle exécution du test. Les essais dépendant d'un téléphone ou d'une machine physique doivent être accompagnés d'une preuve de recette datée.

## Reproduction de Q-11

La correction a été appliquée à la branche de la PR par le commit `d235d90fab902411bc0b7e50ebfc1f97c1d50c0e`. Les fichiers de police proviennent directement de `main` (commit `d49db81254d4a318e09e8afe88f0ef08ef4e1fc4`). Les deux conditions d'ignorance ont été supprimées. Les tests `FasoVerifyTest` (9/9) et `PagesWebIT` (5/5) passent sur les runners Linux et Windows. Q-11 est clôturée ; la vérification par téléphone physique reste suivie séparément en Q-09.
