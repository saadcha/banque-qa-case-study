# Plan de test — Campagne manuelle 01

**Statut :** préparé, non exécuté. **Version à tester :** à renseigner au lancement (commit Git).  
**Testeur :** à renseigner · **Date :** à renseigner · **Environnement :** à renseigner.

## 1. Objectif et références
Vérifier les parcours prioritaires de la banque fictive et comparer les comportements réels aux règles `RB-01` à `RB-13`. Références : [stratégie](01-strategie-de-test.md), [cadrage](../cadrage-et-regles-metier.md), [premiers cas](../ecrans-et-premiers-cas-de-test.md) et [matrice de traçabilité](03-tracabilite.md).

## 2. Préparation de l'environnement
1. Noter le commit (`git rev-parse --short HEAD`), OS, navigateur/version, date et version de l'application.
2. Préférer une **instance de campagne isolée**. La démo persistante partagée a déjà pu être modifiée : ne pas présumer que les soldes sont restés à leur valeur initiale.
3. Vérifier que frontend et API répondent ; utiliser uniquement des comptes et fonds fictifs.
4. Lancer les contrôles automatisés si l'environnement le permet ; noter les résultats réels à part. Vérifier le dernier run GitHub pour le commit testé.

### Instance isolée possible — sans toucher à la démo existante
Dans un terminal, depuis `backend/` (Java 21 et Maven requis) :
```sh
BANQUE_DB_URL='jdbc:h2:file:./data-campagne/banque;DB_CLOSE_ON_EXIT=FALSE' mvn spring-boot:run -Dspring-boot.run.arguments='--server.port=8083'
```
Dans un second terminal, depuis `frontend/` (Node 20 et npm requis) :
```sh
npm ci
API_PROXY_TARGET=http://127.0.0.1:8083 npm run dev -- --port 5175 --strictPort
```
Ouvrir l'adresse affichée pour le port 5175, ou l'aperçu associé dans l'environnement hébergé. La base de campagne est persistante : pour repartir d'un état vierge, **arrêter d'abord le serveur**, sauvegarder si nécessaire puis supprimer seulement le dossier `backend/data-campagne/` ; la prochaine initialisation recréera les données fictives. Ne jamais supprimer `backend/data/` pour cette opération. Sur Windows, adapter la syntaxe des variables d'environnement.

## 3. Jeux de données initiaux — sur base de campagne neuve
| Acteur | Identifiant de démo | Données attendues à la création |
|---|---|---|
| Client A | `client.a@example.test` / `DemoClient123!` | Compte 1 actif : 5 000,00 MAD ; compte 2 actif : 0,00 MAD |
| Client B | `client.b@example.test` / `DemoClient123!` | Compte 3 actif : 1 000,00 MAD ; compte 4 désactivé : 0,00 MAD |
| Admin | `admin@example.test` / `DemoAdmin123!` | Supervision, statuts, audit |

Ce sont des mots de passe publics de démonstration uniquement. **Vérifier** les identifiants et soldes avant chaque cas : une opération précédente modifie la base. Les tests de plafond à 10 000 MAD demandent un jeu spécial avec solde suffisant, actuellement non fourni via l'interface : marquer bloqué jusqu'à préparation contrôlée, sans modifier directement une base utilisée par quelqu'un d'autre.

## 4. Ordre d'exécution proposé
| Lot | Priorité | Cas initiaux | Méthode / note |
|---|---|---|---|
| Smoke | P0/P1 | TC-AUTH-001, TC-AUTH-002, TC-CPT-001 | UI ; vérifier les données avant de poursuivre |
| Sécurité | P0 | TC-SEC-002, historique d'un autre client et source non possédée | UI + API ; TC-SEC-001 mentionne une page et une route détail non disponibles : bloquer cette partie et tester séparément l'historique existant |
| Virements | P0/P1 | TC-VIR-001 à 004, 006 | UI et/ou API ; vérifier avant/après sur les deux comptes ; remettre les données en état ou noter les nouveaux soldes |
| Anti-doublons | P0 | TC-VIR-007 à 009 | API et tests contrôlés ; vérifier solde et nombre d'opérations ; ne pas lancer de simultanéité sur une base partagée |
| Administration / audit | P1 | TC-ADM-001, TC-LOG-001 | Réactiver les comptes changés après le test ; ne pas exposer les secrets |
| Reprise / persistance | P0/P1 | Scénarios à détailler dans la matrice | Demande en attente, second navigateur, redémarrage de l'instance isolée ; une seule demande active par utilisateur |
| Interface | P2 | TC-UI-001 | Clavier, desktop et mobile ; consigner les dimensions et le navigateur |

Les cas `TC-*` du document initial sont des **résumés**. Avant exécution, compléter les étapes détaillées pour chaque cas choisi, y compris la méthode exacte de vérification. Les tests de sécurité et d'API ont besoin d'un cookie de session et d'un jeton CSRF pour les opérations modifiantes ; le frontend gère ces éléments, et une future collection Postman aidera à les manipuler.

## 5. Suivi de l'exécution
Pour chaque cas, noter : ID, commit, date, testeur, environnement/navigateur, préconditions et données constatées, résultat réel, statut (`Non exécuté`, `Réussi`, `Échoué`, `Bloqué`, `Non applicable`), lien vers preuve et bug éventuel. Un cas bloqué n'est ni réussi ni échoué.

## 6. Gestion des anomalies
Un rapport par anomalie : identifiant, titre, version et environnement, préconditions, étapes reproductibles, résultat attendu (règle associée), résultat obtenu, gravité, preuve expurgée et statut. Le correctif doit être suivi d'une nouvelle exécution et d'une non-régression ; ne pas fermer avant vérification.

## 7. Bilan à compléter en fin de campagne
- Version, période et environnement : …
- Nombre de cas prévus / exécutés / réussis / échoués / bloqués : …
- Anomalies par gravité et statut : …
- Couverture des P0 et règles non vérifiées : …
- Tests automatisés et run CI utilisés : …
- Risques résiduels, limites et recommandation motivée : …
