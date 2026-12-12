# Banque fictive — Cadrage et règles métier v0.1

**Statut : proposition à valider avant développement.** Toutes les données, les comptes et les fonds sont fictifs. Ce projet est une simulation de portfolio, pas un service bancaire réel ni une démonstration de conformité réglementaire.

## 1. Objectif
Permettre à un client fictif de consulter ses comptes et d'effectuer des virements internes, tout en offrant à un administrateur une vue de supervision. La priorité QA est l'intégrité des soldes, puis les droits d'accès et la traçabilité.

## 2. Acteurs et droits
- **Client** : consulter uniquement ses propres comptes et opérations ; initier un virement depuis un compte actif dont il est titulaire.
- **Administrateur** : consulter les clients, comptes et opérations ; activer ou désactiver un compte selon les règles définies. Il ne peut pas effectuer de virement à la place d'un client dans la première version.
- **Visiteur** : accéder uniquement à la connexion et aux ressources publiques prévues.

## 3. Périmètre de la première version
Connexion, consultation des comptes et de l'historique, virements immédiats entre comptes de la plateforme, supervision administrateur et journalisation. Une seule devise fictive par installation (MAD), sans conversion. Pas de virements externes, cartes, crédits, frais, notifications réelles ni connexion à une banque.

## 4. Règles métier proposées

| ID | Règle | Critère d'acceptation vérifiable |
|---|---|---|
| RB-01 | Authentification obligatoire | Une requête non authentifiée vers une ressource protégée est refusée. |
| RB-02 | Accès client limité | Un client ne peut consulter ni utiliser le compte d'un autre comme compte source, même en modifiant un identifiant dans l'API. |
| RB-03 | Autorisations administrateur | Les fonctions d'administration sont refusées à un client. |
| RB-04 | Montant valide | Un virement accepte un montant strictement positif, exprimé en MAD avec au maximum deux décimales ; les valeurs invalides sont refusées. |
| RB-05 | Comptes valides | Source et destination existent, sont actives et différentes. |
| RB-06 | Fonds disponibles | Un virement supérieur au solde disponible est refusé ; aucun solde ne change. |
| RB-07 | Plafond par opération | Un virement ne peut dépasser 10 000,00 MAD. Cette valeur est un choix fictif de démonstration à confirmer. |
| RB-08 | Cohérence | Un virement accepté débite la source et crédite la destination du même montant ; les deux écritures réussissent ensemble ou aucune ne s'applique. |
| RB-09 | Demande répétée | Une même clé d'idempotence associée à une même demande ne produit qu'un seul virement ; une clé réutilisée avec un contenu différent est refusée. |
| RB-10 | Historique | Une opération acceptée est visible dans l'historique des comptes concernés, avec montant, date, identifiant et statut. Chaque client ne voit que les données autorisées. |
| RB-11 | Compte désactivé | Un compte désactivé ne peut ni émettre ni recevoir de virement. L'accès à son historique reste possible pour son titulaire. |
| RB-12 | Traçabilité | Les actions sensibles sont journalisées avec acteur, action, date et résultat, sans mot de passe ni jeton dans les journaux. |
| RB-13 | Concurrence | Deux demandes concurrentes ne doivent pas permettre un débit supérieur au solde disponible ; chaque résultat respecte RB-08. |

**À préciser pendant la conception :** format des identifiants, durée de conservation des clés d'idempotence, pagination et messages d'erreur. Les statuts détaillés et plafonds journaliers sont hors périmètre initial sauf décision contraire.

## 5. Parcours prioritaires
1. Client se connecte, consulte ses comptes et son solde.
2. Client réalise un virement valide, puis vérifie les soldes et l'historique.
3. Client tente un virement sans fonds suffisants : refus et soldes inchangés.
4. Client tente d'accéder à un compte appartenant à un autre client : accès refusé.
5. Administrateur consulte les opérations et désactive un compte ; un virement impliquant ce compte est refusé.
6. Une demande est répétée ou envoyée simultanément : aucun double débit et cohérence conservée.

## 6. Premiers risques et priorités QA
| Risque | Impact | Priorité | Approche de test |
|---|---|---|---|
| Débit ou crédit incorrect, perte de cohérence | Critique | P0 | Vérifier les deux soldes, l'historique et l'absence de changements après refus. |
| Accès au compte d'un autre client | Critique | P0 | Tester les identifiants modifiés et chaque rôle via API. |
| Double virement ou concurrence | Critique | P0 | Rejouer une clé et lancer des demandes concurrentes contrôlées. |
| Montants, plafonds et statuts invalides acceptés | Élevé | P1 | Tester les limites et valeurs négatives, nulles ou trop précises. |
| Traçabilité insuffisante ou fuite de secrets | Élevé | P1 | Contrôler les événements et l'absence de données sensibles dans les logs. |
| Historique incorrect ou incomplet | Moyen | P2 | Comparer les opérations et leurs champs aux virements réalisés. |

## 7. Proposition technique
Java 21, Spring Boot, Spring Security et base relationnelle pour l'API ; frontend React dédié, distinct du backend, communiquant avec l'API. Postman, RestAssured, Selenium et GitHub Actions pour les tests et la CI. Les détails d'architecture et de déploiement seront précisés avant l'implémentation. Les montants seront représentés en décimal exact côté serveur, jamais en flottant binaire.

## 8. Définition de terminé pour le cadrage
- Règles et limites validées ; cas ambigus tranchés.
- Acteurs, parcours et risques documentés.
- Premiers scénarios et données de test conçus.
- Backlog initial et architecture préparés avant le développement.
