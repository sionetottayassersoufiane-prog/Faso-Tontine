# Registre des anomalies et limites — FasoTontine

**Mise à jour : 25 décembre 2026**  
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
| Q-09 | QR de reçu photographié et relu avec un vrai téléphone. | Recette manuelle manquante | Non réalisé ; les tests automatisés QR indépendants du PDF passent | Après résolution de Q-11 sur la branche testée, générer un reçu, photographier le QR et importer/lire l'image avec un téléphone réel. |
| Q-10 | Montée en charge et macOS. | Limite de validation | Non testés | Définir un protocole de charge et exécuter la recette sur macOS. |
| Q-11 | Le générateur PDF charge `/polices/DejaVuSans.ttf` et `/polices/DejaVuSans-Bold.ttf`. Ces ressources sont absentes de la branche de la PR #3 et de sa branche cible `feature/nandja-lot-entree-auth-notifications`, ce qui provoque une `NullPointerException` dans `PDType0Font.load`. | Anomalie bloquante de ressource dans `src/sortie/PdfRecu.java` | Reproduite sur la branche testée ; les deux tests PDF sont explicitement ignorés. Les deux fichiers de police ont depuis été ajoutés à `main` par le commit `d49db81254d4a318e09e8afe88f0ef08ef4e1fc4`, mais ce commit n'est pas présent dans la branche cible de la PR #3. | Faire intégrer la correction de polices à la branche cible, puis réactiver et exécuter les deux tests PDF/QR avant de considérer Q-11 comme résolue dans cette PR. |

## Résultats des tests automatisés

- Le ZIP personnel contient exactement 53 annotations `@Test` dans huit classes, ainsi que deux classes d'assistance. Le total est : 1 + 2 + 8 + 6 + 7 + 5 + 23 + 1 = 53. La 23e méthode de `ReglesDeGestionTest.java` est `unMembreNeVoitPasLesNumerosDesAutres`.
- Un test QR autonome supplémentaire a été ajouté ; les classes issues du ZIP comptent donc 54 méthodes de test après cet ajout.
- Trois tests personnels RG01 sont également présents.
- La branche comporte 25 tests préexistants de l'équipe (authentification/autorisations, sécurité HTML et service de notifications).
- La dernière exécution GitHub Actions vérifiée, run **51847480535**, s'est terminée avec succès sur Linux et Windows : **82 tests, 80 réussis, 2 ignorés explicitement, 0 échec et 0 erreur**.
- Les deux tests ignorés sont `FasoVerifyTest.lePdfEstUnA5DontLeQrSeRelit` et `PagesWebIT.unRecuSeTelechargeEtSeVerifieParImage`. Ils ne sont pas comptés comme réussis.
- Le scénario d'intégration Song-Taaba avec PostgreSQL a réussi. Les scripts Linux et Windows ont également démarré l'application et obtenu HTTP 200 sur `/connexion`.

## Règle de clôture

Un point ne passe à « corrigé » ou « validé » qu'après une reproduction documentée, un correctif intégré dans la branche concernée et une nouvelle exécution du test. Les essais dépendant d'un téléphone ou d'une machine physique doivent être accompagnés d'une preuve de recette datée.

## Reproduction de Q-11

Sur la branche de la PR #3, le test PDF a reproduit l'absence de flux de police dans `PdfRecu.police`. Pour ne pas masquer ce défaut ni bloquer les autres suites, les deux cas dépendant du rendu PDF sont explicitement ignorés tant que les ressources ne sont pas disponibles dans cette branche. Le test QR indépendant du PDF vérifie néanmoins le codage et le décodage du contenu QR. Le commit de correction existe sur `main`, mais la PR #3 cible une autre branche ; la correction n'est donc pas encore présente dans son environnement de test.
