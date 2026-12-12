# Stratégie de test — Banque fictive

**Version :** 0.1 · **Statut :** proposition de campagne, à adapter après examen des premiers résultats.

## 1. Objectif et périmètre
Évaluer une simulation bancaire React / Spring Boot, à partir des règles `RB-01` à `RB-13` du [cadrage](../cadrage-et-regles-metier.md). On utilise exclusivement des données fictives. Aucun résultat manuel ni conformité réglementaire ne sont revendiqués dans ce document.

**Dans le périmètre actuel :** authentification et session, rôles, liste de comptes, virements internes, demandes en attente et reprise, historique, administration des statuts, journal d'audit, persistance, interface et parcours responsive de base.

**Hors périmètre ou non disponible :** vraies banques, paiements externes, cartes, crédits, frais et données réelles ; suppression physique de clients, page de détail de compte, route API dédiée au détail et pagination ne sont pas encore disponibles. Tester les fonctions absentes après leur implémentation, pas comme si elles existaient déjà.

## 2. Risques et ordre de priorité
| Priorité | Risque métier ou technique | Impact | Couverture recherchée |
|---|---|---|---|
| P0 | Mauvais débit/crédit ou perte de cohérence | Soldes erronés | Virement nominal, refus sans modification, contrôle des deux comptes et historiques |
| P0 | Double virement, reprise ou concurrence défectueuse | Débit multiple ou découvert | Répétitions, conflit de clé, demandes simultanées et reprise multi-appareil |
| P0 | Accès à une ressource d'un autre client ou à l'administration | Divulgation ou modification non autorisée | Tests de rôle, historique d'autrui, source non possédée, accès direct API |
| P1 | Valeurs, plafonds ou comptes désactivés incorrectement traités | Opérations contraires aux règles | Cas négatifs et limites, y compris API |
| P1 | Événements absents ou secrets exposés | Traçabilité insuffisante | Vérifier acteur, action, date, résultat et absence de mot de passe / jeton |
| P1 | Données ou statut perdus après redémarrage | Incohérence et perte de suivi | Redémarrer une base de test persistante puis vérifier soldes, historique, demandes et audit |
| P2 | Interface inutilisable ou confuse | Parcours client dégradé | Clavier, libellés, affichage mobile/bureau et messages |

## 3. Approche
1. **Lecture des exigences** : identifier attendu, préconditions et ambiguïtés avant toute exécution.
2. **Smoke test manuel** : application disponible, connexion, affichage des comptes, parcours nominal et déconnexion.
3. **Tests fonctionnels et exploratoires** : classes d'équivalence, limites, scénarios négatifs, comportements après erreur et changements de rôle.
4. **Tests API** : vérifier le serveur indépendamment de React, notamment contrôle des droits, protection CSRF et idempotence. Utiliser Postman ou curl ; aucune collection Postman n'est encore livrée.
5. **Tests techniques ciblés** : concurrence et persistance avec tests contrôlés ; ne pas conclure à une sécurité exhaustive sur la base de quelques essais.
6. **Régression** : après correction, rejouer le scénario de l'anomalie et les scénarios liés ; conserver les preuves et identifier le commit testé.

## 4. Automatisation existante et lacunes
Au dernier run CI connu [48921452708](https://github.com/saadcha/banque-qa-case-study/actions/runs/48921452708), 16 tests backend et 3 scénarios navigateur Playwright sont passés, en plus de la compilation React. Ce résultat concerne ce run et sa version, pas une campagne manuelle. Vérifier la CI du commit courant avant toute conclusion.

Les 3 E2E couvrent : échec de connexion ; préparation d'un virement puis reprise dans un second contexte navigateur ; administration et désactivation d'un compte. Les tests backend couvrent notamment authentification, autorisations, audit, persistance, idempotence et concurrence, sans constituer une couverture exhaustive. Des tests API RestAssured et une collection Postman sont disponibles ; leur couverture reste à élargir.

## 5. Niveaux, environnements et preuves
- **Unitaires / intégration :** Maven, base H2 de test isolée.
- **API :** requêtes authentifiées sur une base de campagne isolée ; journaliser statut HTTP, corps pertinent et identifiants de cas, en masquant secrets et cookies.
- **UI :** navigateur sur l'aperçu ou instance dédiée ; tests manuels et Playwright en CI.
- **Persistance :** base H2 fichier isolée ; les tests Playwright utilisent une base en mémoire et ne valident pas à eux seuls la persistance après redémarrage.

Captures, réponses et notes doivent indiquer date, environnement, version/commit, données de test et résultat réel. Ne jamais archiver mot de passe, cookie de session, jeton CSRF ni autres secrets dans une preuve.

## 6. Critères proposés
**Entrée :** version identifiée, application et environnement de test disponibles, comptes fictifs vérifiés, cas et données disponibles, règles examinées ; limites et blocages connus.

**Sortie :** tous les P0 applicables exécutés et aucune anomalie P0/critique ouverte sans décision explicite ; P1 exécutés ou dérogations motivées ; tests de régression et CI vérifiés sur la version candidate ; bilan, preuves et risques résiduels documentés. Ces critères sont des objectifs, pas une déclaration de réussite.

## 7. Limites et décisions ouvertes
- Le journal n'est pas inviolable et ne trace pas tous les rejets techniques ; les migrations Flyway sont limitées à H2 et nécessitent une procédure prudente pour les anciennes bases.
- La reprise inter-appareil nécessite que les appareils puissent joindre le même serveur et que sa base soit conservée.
- La règle RB-12 est plus ambitieuse que la couverture d'audit actuelle : documenter cet écart, puis décider de son traitement.
- La valeur du plafond de 10 000 MAD et la devise MAD sont des choix fictifs validés ; les scénarios à fort solde nécessitent un jeu de données dédié.
