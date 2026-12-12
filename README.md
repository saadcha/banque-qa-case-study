# Banque fictive — projet Dev + QA

![CI](https://github.com/saadcha/banque-qa-case-study/actions/workflows/ci.yml/badge.svg)

Simulation bancaire pour portfolio QA. Aucune connexion à une vraie banque et aucun fonds réel. Le projet est en construction.

## Projet en bref

Ce projet de portfolio QA junior simule une banque en **MAD**, sans argent ni données réels. Il permet de tester des parcours client et administrateur, avec un plafond fictif de **10 000 MAD par virement**. L'application et les tests ont été construits avec l'aide d'un assistant IA ; les résultats automatiques ci-dessous ne sont pas une campagne manuelle.

### Aperçu de l'application
Captures produites avec Playwright sur une base H2 en mémoire isolée et des données fictives. Le détail administrateur montre un virement de démonstration de 100 MAD ; ce n'est pas une preuve de test manuel.

<details><summary>Connexion</summary>

![Page de connexion de la banque fictive](docs/captures/01-connexion.png)
</details>

<details><summary>Comptes et parcours client</summary>

![Espace client et comptes fictifs](docs/captures/02-espace-client.png)
</details>

<details open><summary>Détail du compte administrateur</summary>

![Détail administrateur avec virement de démonstration](docs/captures/03-detail-administrateur.png)
</details>

### Démarche QA et risques prioritaires
- **P0 — argent fictif :** préserver les soldes, empêcher le découvert et les doubles virements ; tester les rejets, la concurrence et l'idempotence.
- **P0 — sécurité :** vérifier les rôles, la session, le CSRF et l'accès aux comptes d'autrui, à la fois côté API et interface.
- **P1 — traçabilité et reprise :** examiner l'historique, l'audit, la persistance et la réaction à des erreurs simulées.
- Les documents de stratégie, plan, cas et traçabilité sont des **supports de campagne**. Les tests manuels et rapports d'anomalies produit restent à exécuter et à remplir avec des preuves réelles.

### Outils et résultats observés
| Niveau | Outils | Exemple de résultat réel |
|---|---|---|
| API, intégration, concurrence | Java 21, Spring Boot, JUnit, RestAssured, H2, Maven | 30 tests backend réussis dans la [CI du commit `a3ee018`](https://github.com/saadcha/banque-qa-case-study/actions/runs/48982911327). |
| Navigateur | React, Playwright, Selenium Java | Dans ce même run : 5 tests Playwright et 3 Selenium réussis ; compilation React réussie. |
| Collection API | Postman / Newman | Sur une base mémoire isolée : 27 requêtes et 34 assertions réussies. [Journal de cette exécution](docs/preuves/newman-execution.txt). |
| Livraison | Git, GitHub Actions, Flyway | Tests et build automatisés ; migrations H2 versionnées. |

Les chiffres sont ceux de ces **exécutions précises**, pas une couverture complète ni la preuve que la version actuelle est exempte d'anomalies. Le [badge CI](https://github.com/saadcha/banque-qa-case-study/actions/workflows/ci.yml) permet de consulter les runs plus récents. Les captures sont issues d'une [exécution dédiée](https://github.com/saadcha/banque-qa-case-study/actions/runs/48984303361).

### Anomalies et incidents observés
- **Incident de test automatisé corrigé :** un sélecteur Playwright correspondait à plusieurs éléments après la création d'un client ; la [CI a échoué](https://github.com/saadcha/banque-qa-case-study/actions/runs/48923446773), puis le [sélecteur a été rendu exact](https://github.com/saadcha/banque-qa-case-study/commit/29c91e31c39392793cf670d0626acf5241f2f971) et la [CI suivante a réussi](https://github.com/saadcha/banque-qa-case-study/actions/runs/48923584480). C'est un problème du test, pas une anomalie fonctionnelle prouvée du produit.
- **Anomalies fonctionnelles manuelles :** campagne non encore exécutée ; aucun bug manuel n'est revendiqué. Utiliser le [modèle de rapport](qa-documentation/04-modele-rapport-bug.md) pour documenter les découvertes futures.

### Limites principales
H2 en mémoire et pannes injectées ne remplacent pas des tests de charge, de panne réelle ou multi-instance. L'audit n'est ni exhaustif ni inviolable. L'archivage conserve les données et ne constitue pas un effacement ; il n'y a pas de réactivation client. Aucune sécurité, conformité réglementaire ou aptitude à la production n'est garantie. Pour préparer l'entretien : [fiche de présentation](docs/fiche-entretien.md).

## État actuel
React/Vite et API Spring Boot : connexion et déconnexion par session, protection CSRF, liste des comptes du client connecté et base H2 sur fichier avec données fictives, conservées au redémarrage. Virements internes, historique et première interface administrateur sont disponibles ; la création, la modification et l’archivage logique des clients fictifs sont disponibles ; le détail des comptes et de leurs opérations est accessible à l’administrateur. La base locale se trouve dans `backend/data/`, exclu de Git ; les tests utilisent une base en mémoire distincte. Ce n'est pas une application de production.

Compte de démonstration : `client.a@example.test` / `DemoClient123!`. Ces identifiants publics sont uniquement destinés à la démo locale. Voir `architecture-et-api.md` et les documents de cadrage.

## Lancer en développement
Prérequis : Java 21, Maven 3.9+, Node.js 20 et npm.

Dans un premier terminal :
```sh
cd backend
mvn spring-boot:run
```
Dans un second :
```sh
cd frontend
npm ci
npm run dev
```
Ouvrir l'adresse affichée par Vite (normalement http://localhost:5173). En développement, Vite relaie `/api` vers l'API sur le port 8081.

Tests backend : `cd backend && mvn test`. Compilation frontend : `cd frontend && npm ci && npm run build`.

## Virement de démonstration
Connectez-vous avec le compte client A, puis utilisez le numéro de compte destinataire fictif `3` (client B). Le montant maximal est de 10 000 MAD, sous réserve du solde. Les demandes de virement et leur résultat sont conservés côté serveur. Après reconnexion, même sur un autre appareil, retrouvez la demande pour la confirmer ou consulter son résultat. Le serveur évite un double débit lors des reprises ; vérifiez l’historique avant d’annuler une demande ou d’en créer une autre.

## Administration de démonstration
Identifiants locaux : `admin@example.test` / `DemoAdmin123!`. L’administrateur peut créer et consulter des clients fictifs (adresse en `.test` et mot de passe de 12 caractères minimum), consulter les comptes et virements, activer ou désactiver un compte et consulter le journal persistant : connexions, déconnexions, accès refusés, virements et changements de statut, succès ou échecs selon les cas traités. Il ne stocke ni mot de passe ni clé de requête. Les requêtes rejetées avant les contrôleurs (par exemple JSON mal formé) ne sont pas toutes couvertes. Ce journal local n’est ni inviolable, ni une solution d’audit de production.

## CI
Le workflow `.github/workflows/ci.yml` prévoit les tests Maven et la compilation React. Il lance les tests backend, compile le frontend et teste les parcours navigateur avec Playwright et Chromium.

## Données locales
La base H2 est initialisée une seule fois et conservée dans `backend/data/`. L’arrêter avant toute sauvegarde ou suppression du fichier. Ne pas y stocker de données réelles ; la perte du dossier entraîne la perte des données locales. Le schéma H2 est versionné avec Flyway (`backend/src/main/resources/db/migration`) et validé par Hibernate au démarrage. Les scripts visent H2, pas une base de production.

### Ancienne base sans historique Flyway
La migration automatique à partir d'une base non vide est **désactivée par défaut**, pour éviter de considérer à tort un schéma inconnu comme compatible. Pour conserver une ancienne base de cette démo : arrêter l'application ; sauvegarder le fichier de base ; vérifier que le schéma correspond à V1 ; tester d'abord sur une copie ; puis démarrer une seule fois avec `SPRING_FLYWAY_BASELINE_ON_MIGRATE=true`. Flyway marque V1 comme point de départ et applique V2 puis V3 ; Hibernate valide ensuite le schéma. Ne jamais activer ce réglage sur une base inconnue ou réelle. Les comptes existants reçoivent un nom neutre dans V2. En cas de doute, conserver la sauvegarde et ne pas procéder.

## Tests navigateur
`cd frontend && npm ci && npx playwright install chromium && npm run test:e2e`. Les tests démarrent leur propre API (base en mémoire) et frontend sur les ports 8082 et 5174 ; Maven et Java 21 doivent être disponibles. Ils n’utilisent pas la base de démonstration.

## Documentation QA
- [Stratégie de test basée sur les risques](qa-documentation/01-strategie-de-test.md)
- [Plan de campagne et environnement isolé](qa-documentation/02-plan-de-test.md)
- [Matrice de traçabilité initiale](qa-documentation/03-tracabilite.md)
- [Modèle de rapport d’anomalie](qa-documentation/04-modele-rapport-bug.md)

Les cas manuels sont préparés, pas encore exécutés.

## Tests API Postman et RestAssured
- Importer `tests-api/banque-postman-collection.json` dans Postman. Exécuter les dossiers dans l'ordre sur une **base de test neuve isolée** : le scénario crée un virement de 1 MAD et un client fictif archivé. Adapter `baseUrl` ; les requêtes utilisent les cookies de session et récupèrent un nouveau jeton CSRF après chaque connexion.
- `RestAssuredApiTest` est exécuté avec `mvn test` ; il teste les appels HTTP, l'authentification, les droits, le CSRF et des montants invalides.

### Modification et archivage des clients
L'administrateur peut modifier le nom et l'adresse fictive `.test`. Changer l'adresse impose au client de se reconnecter avec la nouvelle adresse. La suppression est un **archivage logique**, pas une suppression physique : l'historique et les données sont conservés, la connexion est bloquée et les comptes sont désactivés. L'archivage est refusé si un compte a un solde non nul ou si une demande de virement reste ouverte. Il n'existe pas encore d'interface de réactivation ni de procédure d'effacement des données.

L'audit trace aussi les modifications, archivages et JSON mal formés concernés, avec l'identifiant du client lorsque disponible. Il n'est ni immuable ni exhaustif : il ne remplace pas un audit bancaire de production.

### Détail des comptes et politique d'archivage
L'administrateur accède au détail d'un compte (`GET /api/admin/accounts/{id}`) : propriétaire fictif, statut du client et du compte, solde et opérations associées. Les consultations réussies et les comptes introuvables sont journalisés ; les clients n'y ont pas accès.

**Décision pour cette version : pas de réactivation d'un client archivé.** Une éventuelle réactivation demanderait des règles explicites (identité, sécurité, historique et état des comptes), et ne doit pas remettre automatiquement les comptes en service. L'archivage bloque la connexion et désactive les comptes, mais conserve nom, adresse, empreinte du mot de passe, comptes, opérations et événements d'audit ; l'adresse reste réservée. Il n'y a ni durée de conservation automatique, ni effacement ou anonymisation, ni fonctionnalité d'export des données personnelles. Données fictives uniquement : ce dispositif n'est pas une politique de conformité RGPD.

Les tests de concurrence utilisent H2 en mémoire et des threads locaux : ils vérifient des invariants choisis mais ne prouvent pas le comportement d'une base de production ou sous forte charge. L'audit demeure modifiable, non exhaustif et dépendant de la disponibilité de sa base ; les limites et erreurs d'infrastructure ne sont pas toutes testées.

### Renforcement QA et Selenium
Les tests Maven incluent une course pour une même clé avec des montants différents, et une injection de panne simulée au niveau de l'écriture du virement ou de l'audit. Ces tests vérifient l'annulation des débits et l'absence de doublon après reprise ; ils ne coupent pas réellement une base, ne couvrent pas toutes les fenêtres de panne et ne remplacent pas un test de charge ou de résilience d'infrastructure. Les tests Playwright vérifient aussi l'affichage et la reprise après une erreur réseau simulée sur l'historique.

Un module distinct [Selenium Java](tests-ui-selenium/README.md) couvre trois parcours dans Chrome avec captures en cas d'échec. La CI lance Playwright et Selenium séparément, avec chacun sa propre base mémoire. Les tests Selenium modifient la base : suivre les consignes d'isolation du module.
