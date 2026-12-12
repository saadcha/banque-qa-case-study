# Architecture et contrat API — v0.1

## Vue d'ensemble
Un frontend React (Vite) sert l'interface ; une API Spring Boot distincte porte les règles métier et la sécurité ; une base relationnelle stockera les données. En développement, Vite relaie `/api` vers Spring sur le port 8081 : le navigateur utilise des URL relatives. Aucune intégration bancaire réelle.

## Modèle cible (à implémenter)
- **Utilisateur** : identifiant, email unique, mot de passe haché, rôle CLIENT ou ADMIN.
- **Compte** : identifiant, propriétaire, statut ACTIF/DESACTIVE, devise MAD, solde décimal exact. Un utilisateur peut posséder plusieurs comptes.
- **Virement** : identifiant, source, destination, montant décimal, statut et date ; clé d'idempotence associée à l'auteur et empreinte de la demande.
- **Journal d'audit** : acteur, action, date et résultat, sans secret.

Les modifications de solde et la création du virement doivent être atomiques. La stratégie de verrouillage et les contraintes de base seront testées contre les accès concurrents ; le frontend n'est jamais la source d'autorité pour les droits ou montants.

## Contrats envisagés — non implémentés
Toutes les routes ci-dessous sont des propositions ; codes et schémas seront finalisés avant leur implémentation. Les montants seront envoyés comme chaînes décimales (ex. `"100.00"`) pour éviter les erreurs de flottants.

| Méthode | Route | Rôle / intention |
|---|---|---|
| POST | `/api/auth/login` | Public : authentification |
| GET | `/api/accounts` | Client : lister ses comptes |
| GET | `/api/accounts/{id}` | Client propriétaire : détail |
| GET | `/api/accounts/{id}/transactions` | Client propriétaire : historique |
| POST | `/api/transfers` | Client : créer un virement, en-tête `Idempotency-Key` obligatoire |
| GET | `/api/admin/accounts` | Administrateur : liste des comptes |
| GET | `/api/admin/accounts/{id}` | Administrateur : détail et historique du compte |
| PATCH | `/api/admin/accounts/{id}/status` | Administrateur : modifier le statut |
| GET | `/api/admin/transfers` | Administrateur : superviser les virements |

Une erreur de validation renverra un code 4xx et un corps exploitable sans divulguer de secrets ; une erreur non prévue sera générique. Le format de session et la durée de conservation des clés d'idempotence restent à décider. L'autorisation sera vérifiée côté serveur pour chaque compte et action.

## État du squelette
Implémentés : `GET /api/health`, `GET /api/csrf`, `POST /api/auth/login` (formulaire `username` / `password`), `POST /api/auth/logout`, `GET /api/auth/me` et `GET /api/accounts`. Authentification par session HTTP et protection CSRF ; les comptes sont filtrés par utilisateur. Base H2 sur fichier persistant ; les tests utilisent H2 en mémoire isolée. Les mots de passe de démo sont hachés en base. Les virements internes et l’historique par compte sont implémentés avec transaction et clés d’idempotence. La clé est conservée côté serveur dans la base persistante, la demande et son résultat sont stockés côté serveur et récupérables après reconnexion sur un autre appareil. L’exécution et le résultat sont enregistrés dans une même transaction ; la suppression vérifie le statut observé pour éviter une annulation obsolète. Une seule demande active est autorisée par utilisateur. Une première administration permet de consulter comptes et virements, modifier le statut et consulter un journal persistant des connexions, déconnexions, accès refusés, virements et changements de statut, succès et échecs traités. Les rejets avant contrôleur (par exemple JSON mal formé) ne sont pas tous tracés ; le journal n’est ni inviolable ni conçu pour la production. Un workflow CI couvre les tests backend, la compilation React et les parcours navigateur Playwright. Les scénarios manuels QA restent non exécutés.

## Migrations et clients fictifs
Flyway gère trois migrations H2 : V1 initialise le schéma, V2 ajoute le nom des utilisateurs, V3 ajoute le statut client et la cible d’audit ; Hibernate valide le résultat. Une base antérieure non vide nécessite une sauvegarde et une initialisation Flyway explicite après vérification du schéma V1 (voir README). Un administrateur peut lister et créer des clients fictifs en `.test` ; chaque nouveau client reçoit un compte actif à 0 MAD. Un administrateur peut modifier un client ou l’archiver (suppression logique) si les soldes sont nuls et qu’aucune demande ne reste ouverte ; ses comptes sont désactivés et les données conservées.

Le détail administrateur contient le propriétaire fictif, statut, solde et opérations ; chaque consultation autorisée ou échec 404 est tracé. Les clients archivés ne peuvent pas être réactivés dans cette version. Voir README pour les données conservées et les limites.
