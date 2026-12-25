# Registre des anomalies et limites — FasoTontine

**Mise à jour : 25 décembre 2026**  
**Responsable qualité :** Cédric Kaboré

Ce registre distingue les risques déjà mentionnés dans le rapport initial des essais que l'équipe n'a pas encore exécutés. Aucun de ces points ne doit être présenté comme un défaut reproduit sans preuve.

| ID | Point à suivre | Nature | État | Action attendue |
|---|---|---|---|---|
| Q-01 | Pas de vérification du numéro par SMS lors de la création du compte ; les notifications sont simulées. | Risque fonctionnel/sécurité | Signalé dans le rapport fourni, non retesté | Définir un parcours de vérification du numéro avant usage réel. |
| Q-02 | Première création d'un compte sans PIN initial : risque qu'une personne connaissant le numéro réserve le compte avant son titulaire. | Risque sécurité | Signalé dans le rapport fourni, non retesté | Exiger une preuve de possession du numéro ou un mécanisme d'activation contrôlé. |
| Q-03 | Sessions conservées en mémoire. | Limite technique | Signalée, non retestée | Évaluer persistance, expiration et comportement en redémarrage. |
| Q-04 | HTTPS non intégré dans la configuration fournie. | Limite sécurité/déploiement | Signalée, non retestée | Déployer derrière un reverse proxy TLS avant exposition réseau. |
| Q-05 | Pas de pool de connexions PostgreSQL. | Limite technique | Signalée, non retestée | Évaluer l'ajout d'un pool et les limites de connexions. |
| Q-06 | Parcours USSD multi-tontines avec un écran supplémentaire de sélection. | Comportement UX connu | Signalé, non retesté | Vérifier la longueur des réponses et la cohérence de la session. |
| Q-07 | Scripts Windows `lancer.bat` et `test.bat` non essayés sur une machine Windows propre. | Recette manuelle manquante | À tester | Exécuter le guide sur une installation neuve et consigner chaque blocage. |
| Q-08 | Démarrage Docker/PostgreSQL et tests d'intégration non validés manuellement. | Recette manuelle manquante | À tester | Exécuter `docker compose up -d`, créer la base de test et lancer `test.sh` ou `test.bat`. |
| Q-09 | QR code de reçu non photographié et relu avec un vrai téléphone. | Recette manuelle manquante | À tester | Générer un reçu, photographier le QR et importer/lire l'image avec un téléphone réel. |
| Q-10 | Montée en charge et macOS non testés. | Limite de validation | À tester | Définir un protocole de charge et exécuter la recette sur macOS. |
| Q-11 | Le générateur PDF charge /polices/DejaVuSans.ttf et /polices/DejaVuSans-Bold.ttf, mais le dépôt ne contient que src/ressources/polices/LICENCE.txt. PDType0Font.load reçoit donc un flux nul et déclenche une NullPointerException. | Anomalie bloquante de ressource dans src/sortie/PdfRecu.java | Reproduite en CI le 25/12/2026 ; non corrigée dans ce lot | L’équipe responsable de la sortie PDF doit ajouter les deux polices autorisées (avec leurs licences) ou utiliser des polices intégrées disponibles, puis réactiver les deux essais PDF/QR actuellement conditionnés. |

## Résultats de tests connus

- Le lot de Cédric ajoute trois tests RG01 et la CI Maven a réussi sur le commit correspondant.
- Deux tests d'architecture/cloisonnement du dossier de test ont été ajoutés sur la branche de Cédric ; leur validation dépend de l'exécution CI associée.
- Le dossier ZIP contient 53 annotations `@Test` dans huit classes de test, plus deux classes d'assistance. Le total se reconstitue ainsi : 1 + 2 + 8 + 6 + 7 + 5 + 23 + 1 = 53. L'écart ancien de 52 venait d'un comptage erroné de 22 au lieu de 23 annotations dans ReglesDeGestionTest.java ; la 23e est unMembreNeVoitPasLesNumerosDesAutres.
- Les 53 tests du ZIP ne sont pas encore tous portés dans le dépôt actuel. La réussite de la CI ne prouve donc pas leur exécution.

## Règle de clôture

Un point ne passe à « corrigé » ou « validé » qu'après une reproduction documentée, un correctif si nécessaire et une nouvelle exécution du test concerné. Les essais dépendant d'un téléphone ou d'une machine Windows doivent être accompagnés d'une preuve de recette datée.


## Reproduction Q-11

La CI a compilé les sources et exécuté les tests unitaires. Le test FasoVerifyTest.lePdfEstUnA5DontLeQrSeRelit a échoué dans PdfRecu.police parce que la ressource DejaVu attendue est absente. Le dépôt contient uniquement le fichier de licence dans src/ressources/polices. Ce défaut est dans la contribution de génération PDF du projet, pas dans les assertions métier du testeur. Pour ne pas masquer le problème ni bloquer les autres suites, les deux cas dépendant du rendu PDF sont explicitement ignorés tant que les polices ne sont pas livrées ; un test QR indépendant du PDF vérifie néanmoins le codage et le décodage du contenu QR.
