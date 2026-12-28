# Décisions d'architecture

## ADR-001 : Java au lieu de Python, Flask et SQLAlchemy

Statut : **accord de l'enseignant confirmé par le chef de projet le 28 décembre 2026**. La pièce justificative écrite n'a pas été fournie au dépôt.

### Contexte
La fiche G3 impose Python 3, Flask, SQLAlchemy, PostgreSQL, pytest et import-linter. Le groupe a choisi de travailler en Java.

### Décision
Nous retenons Java 17, le serveur HTTP du JDK à la place de Flask, JDBC à la place de SQLAlchemy et JUnit à la place de pytest. Un test d'architecture maison remplace import-linter. PostgreSQL, l'architecture hexagonale et le Kanban restent au programme.

### Ce que ça change
Le groupe maîtrise Java et le test d'architecture protège la frontière du cœur. En revanche, la comparaison avec G4 et G5 mélange l'effet du langage et celui de l'architecture. Le critère de respect de l'architecture peut donc être plafonné même avec cette fiche.

### Retour en arrière
Les ports, les cas d'utilisation et les tests se transposent un par un en Python. Le schéma SQL et les écrans restent identiques.

## ADR-002 : Un seul projet, le cœur dans son dossier

Statut : acceptée

Un seul `pom.xml` suffit pour garder le projet simple à lire et à installer. Le cœur se trouve dans `src/domaine`, les demandes entrent par `src/entree` et la technique se trouve dans `src/sortie`. Deux modules Maven auraient permis au compilateur de vérifier cette frontière. Ici, c'est `ArchitectureTest` qui s'en charge : il échoue dès que le cœur importe autre chose que lui-même, `java.time` et `java.util`.

## ADR-003 : Serveur HTTP du JDK et pages écrites en Java

Statut : acceptée

`com.sun.net.httpserver` et un petit routeur suffisent pour quelques dizaines de routes. Il n'y a ni JavaScript ni cadriciel. Les sessions, le jeton CSRF et l'échappement HTML sont donc à notre charge. Ils sont concentrés dans `Echange`, `Gabarit` et `Html`.

## ADR-004 : Les opérations ne se modifient jamais

Statut : acceptée

Une erreur crée une écriture `CORRECTION` de montant opposé, avec auteur, date et motif (RG10). Un déclencheur de la base garantit cette règle.

## ADR-005 : File d'attente dans une table

Statut : acceptée

La table `messages` évite d'installer Redis. L'envoi se fait dans la transaction qui réserve les messages, ce qui reste acceptable avec des canaux simulés. Avec un vrai fournisseur, il faudrait réserver, valider, puis envoyer.

## ADR-006 : Un verrou par tontine

Statut : acceptée

Chaque écriture commence par `SELECT … FOR UPDATE` sur la tontine. Deux appuis sur « Encaisser » passent l'un après l'autre et le second est refusé. Une contrainte d'unicité seule ne convenait pas, puisqu'une cotisation corrigée doit pouvoir être ressaisie.

## ADR-007 : La cotisation est une opération typée

Statut : acceptée

La fiche G3 cite l'entité Cotisation. Cotisation, pénalité, versement et correction ont les mêmes attributs. Nous les représentons donc par des `Operation` distinguées par `TypeOperation`. Le journal reste unique et RG10 s'applique d'un seul bloc.

## ADR-008 : Reçus vérifiables (FasoVerify)

Statut : acceptée

Le reçu est un instantané en ajout seul, créé dans la transaction de l'encaissement. Son état est recalculé à chaque consultation à partir des corrections. Un PDF ancien ne prouve donc rien à lui seul. Le QR code ne porte qu'un jeton aléatoire. PDFBox produit le PDF et ZXing le QR code, derrière des ports du domaine.

Le scan se fait par envoi d'une photo au serveur, sans JavaScript, conformément au cahier qui interdit le JavaScript écrit à la main. Il n'y a donc pas de lecture vidéo en direct ni de bouton de partage.

## ADR-009 : Code PIN facultatif à l'inscription

Statut : acceptée

La présidence peut inscrire un membre sans code PIN. Il le choisit alors à sa première connexion. Sans vérification par SMS, une personne qui connaît son numéro pourrait créer ce compte avant lui. Donner un PIN initial ferme ce risque.
