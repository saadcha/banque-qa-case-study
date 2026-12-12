# Banque fictive — Écrans React et premiers cas de test

**Version 0.1 — document initial de conception.** Certains écrans et routes décrits ci-dessous ne sont pas encore implémentés. Voir `qa-documentation/02-plan-de-test.md` et `qa-documentation/03-tracabilite.md` pour les écarts actuels. Les cas manuels restent non exécutés ; aucun résultat manuel n'est revendiqué. Référence : `cadrage-et-regles-metier.md`.

## 1. Écrans prévus

### Connexion — `/connexion`
- Champs : adresse e-mail et mot de passe ; bouton « Se connecter ».
- Messages compréhensibles en cas de champs manquants ou d'identifiants incorrects, sans révéler lequel est erroné.
- Après connexion, accès à l'espace correspondant au rôle ; absence d'accès aux pages protégées sans session.

### Tableau de bord client — `/comptes`
- Liste des comptes du client : nom, identifiant masqué si pertinent, statut, solde en MAD.
- Accès au détail de chaque compte et au formulaire de virement.
- États prévus : chargement, absence de comptes, erreur de chargement.

### Détail et historique — `/comptes/:id`
- Solde et statut du compte, historique paginé ou navigable ; date, montant, sens, statut et référence de chaque opération.
- Un client ne doit pas pouvoir voir le compte d'un autre, y compris en modifiant l'URL.

### Nouveau virement — `/virements/nouveau`
- Source parmi les comptes autorisés, identifiant de destination, montant en MAD ; bouton de vérification.
- Afficher les erreurs de saisie ; présenter un récapitulatif avant confirmation explicite.
- Après confirmation : résultat clair et référence, ou erreur sans annoncer de succès. Une demande répétée avec la même clé ne doit pas créer deux virements.
- En cas de réponse réseau incertaine, avertir le client et lui permettre de vérifier l'historique ; ne pas affirmer que le virement a échoué sans confirmation.

### Administration — `/admin`
- Liste des clients et comptes avec état ; accès au détail et aux opérations.
- Action d'activation/désactivation avec confirmation et retour clair.
- Accès réservé à l'administrateur, contrôlé aussi par l'API.

### Navigation et qualité transversale
- Déconnexion, navigation cohérente, gestion de session expirée, erreurs et chargements visibles.
- Mise en page adaptée au mobile et au bureau ; champs étiquetés, navigation clavier, focus visible et messages d'erreur associés aux champs.
- Les routes et libellés sont des propositions, ajustables à la conception.

## 2. Jeux de données prévus
Créer des données fictives réinitialisables pour les tests :
- **Client A** : compte A1 actif, solde 5 000,00 MAD ; compte A2 actif, solde 0,00 MAD.
- **Client B** : compte B1 actif, solde 1 000,00 MAD ; compte B2 désactivé.
- **Administrateur** : compte distinct avec rôle administrateur.
- Identifiants et mots de passe fictifs à documenter dans l'environnement de test uniquement. Remettre les données à leur état initial avant chaque cas qui modifie un solde ou un statut.

## 3. Premiers cas de test — à exécuter après développement

| ID | Priorité | Règle | Préconditions | Étapes résumées | Résultat attendu | Statut |
|---|---|---|---|---|---|---|
| TC-AUTH-001 | P0 | RB-01 | Client A actif | Se connecter avec des identifiants valides. | Tableau de bord de A affiché. | Non exécuté |
| TC-AUTH-002 | P1 | RB-01 | Aucune session | Tenter une connexion avec un mot de passe incorrect. | Connexion refusée, message générique ; aucun accès protégé. | Non exécuté |
| TC-SEC-001 | P0 | RB-02 | Client A connecté | Ouvrir l'URL du compte B1 et appeler son détail via l'API. | Accès refusé dans les deux cas ; aucune donnée du compte B divulguée. | Non exécuté |
| TC-SEC-002 | P0 | RB-03 | Client A connecté | Accéder à l'administration puis appeler son API. | Accès refusé dans l'interface et l'API. | Non exécuté |
| TC-CPT-001 | P1 | RB-02 | Client A connecté ; données initiales | Ouvrir le tableau de bord. | A1 et A2 sont visibles avec les bons soldes ; aucun compte de B visible. | Non exécuté |
| TC-VIR-001 | P0 | RB-04, 05, 08, 10 | Soldes initiaux ; client A connecté | Virer 100,00 MAD de A1 vers B1 et confirmer. | Succès ; A1 = 4 900,00, B1 = 1 100,00 MAD ; opération visible dans les historiques autorisés. | Non exécuté |
| TC-VIR-002 | P0 | RB-06, 08 | Soldes initiaux ; client A connecté | Demander 5 000,01 MAD de A1 vers B1. | Refus pour fonds insuffisants ; soldes inchangés, aucun virement accepté. | Non exécuté |
| TC-VIR-003 | P1 | RB-04 | Client A connecté | Tester 0, -1 et 1,001 MAD, individuellement. | Chaque valeur est refusée ; aucune opération acceptée ni changement de solde. | Non exécuté |
| TC-VIR-004 | P1 | RB-05 | Client A connecté | Choisir A1 comme source et destination. | Refus ; solde inchangé. | Non exécuté |
| TC-VIR-005 | P1 | RB-07 | A1 actif avec au moins 10 000,01 MAD | Tester séparément 10 000,00 puis 10 000,01 MAD vers B1 en réinitialisant les données. | 10 000,00 est accepté ; 10 000,01 est refusé sans mouvement. | Non exécuté |
| TC-VIR-006 | P1 | RB-11 | B2 désactivé ; client A connecté | Tenter un virement de A1 vers B2. | Refus ; soldes inchangés. | Non exécuté |
| TC-VIR-007 | P0 | RB-09 | Soldes initiaux ; clé d'idempotence connue | Envoyer deux fois à l'API une même demande valide avec la même clé. | Un seul virement, un seul débit et un seul crédit. | Non exécuté |
| TC-VIR-008 | P0 | RB-09 | Un premier virement avec une clé est accepté | Réutiliser la clé avec un montant différent. | Nouvelle demande refusée ; aucun second mouvement. | Non exécuté |
| TC-VIR-009 | P0 | RB-13 | A1 = 5 000,00 MAD | Soumettre simultanément deux virements distincts de 4 000,00 MAD depuis A1. | Au plus un est accepté ; A1 ne devient pas négatif et les soldes/historiques restent cohérents. | Non exécuté |
| TC-ADM-001 | P1 | RB-03, 11 | Administrateur connecté ; B1 actif | Désactiver B1 puis tenter un virement vers B1. | Désactivation confirmée ; virement refusé ; soldes inchangés. | Non exécuté |
| TC-LOG-001 | P1 | RB-12 | Accès autorisé aux journaux de test | Effectuer une action sensible puis consulter le journal. | Acteur, action, date et résultat présents ; aucun mot de passe ou jeton exposé. | Non exécuté |
| TC-UI-001 | P2 | Qualité UI | Interface disponible sur mobile et bureau | Naviguer au clavier et soumettre un formulaire incomplet. | Focus visible, champs étiquetés, erreurs associées et lisibles ; contenu utilisable aux deux tailles. | Non exécuté |

## 4. Pour chaque exécution
Noter la date, la version testée, l'environnement, les données utilisées, le résultat réel et le statut Réussi/Échoué/Bloqué. Joindre une preuve pertinente en masquant les secrets. En cas d'écart, ouvrir un rapport avec étapes, attendu, obtenu, gravité et preuve.

## 5. Étape suivante
Préciser l'architecture React / API Spring, le modèle de données et les contrats d'API, puis créer le squelette du projet. Ces cas seront affinés quand les contrats et écrans seront stabilisés.
