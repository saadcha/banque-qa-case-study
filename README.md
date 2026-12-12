# Banque fictive — projet Dev + QA

![CI](https://github.com/saadcha/banque-qa-case-study/actions/workflows/ci.yml/badge.svg)

Simulation bancaire pour portfolio QA. Aucune connexion à une vraie banque et aucun fonds réel. Le projet est en construction.

## État actuel
React/Vite et API Spring Boot : connexion et déconnexion par session, protection CSRF, liste des comptes du client connecté et base H2 sur fichier avec données fictives, conservées au redémarrage. Virements internes, historique et première interface administrateur sont disponibles ; détail des comptes et gestion des clients restent à construire. La base locale se trouve dans `backend/data/`, exclu de Git ; les tests utilisent une base en mémoire distincte. Ce n'est pas une application de production.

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
Connectez-vous avec le compte client A, puis utilisez le numéro de compte destinataire fictif `3` (client B). Le montant maximal est de 10 000 MAD, sous réserve du solde. En cas de réponse incertaine, réessayez avec le même bouton : la demande et sa clé sont conservées dans le stockage de cet onglet après rechargement. Le stockage peut disparaître à la fermeture de l’onglet, et n’est pas partagé entre appareils : vérifiez toujours l’historique avant d’effacer la demande ou d’en créer une autre.

## Administration de démonstration
Identifiants locaux : `admin@example.test` / `DemoAdmin123!`. L’administrateur peut consulter les comptes et virements, activer ou désactiver un compte et consulter le journal persistant : connexions, déconnexions, accès refusés, virements et changements de statut, succès ou échecs selon les cas traités. Il ne stocke ni mot de passe ni clé de requête. Les requêtes rejetées avant les contrôleurs (par exemple JSON mal formé) ne sont pas toutes couvertes. Ce journal local n’est ni inviolable, ni une solution d’audit de production.

## CI
Le workflow `.github/workflows/ci.yml` prévoit les tests Maven et la compilation React. Il lance les tests backend et compile le frontend ; aucun test E2E navigateur n’y est encore intégré.

## Données locales
La base H2 est initialisée une seule fois et conservée dans `backend/data/`. L’arrêter avant toute sauvegarde ou suppression du fichier. Ne pas y stocker de données réelles ; la perte du dossier entraîne la perte des données locales. Le schéma est maintenu automatiquement pour la démo, sans système de migrations.
