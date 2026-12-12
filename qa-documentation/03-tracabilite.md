# Matrice de traçabilité initiale

**Statut : planification, pas un rapport d'exécution.** Les `TC-*` renvoient à [la liste initiale](../ecrans-et-premiers-cas-de-test.md). Les cas `À créer` nécessitent une fiche détaillée avant exécution. Une couverture prévue n'est pas une preuve que le cas a réussi.

| Règle | Risque | Cas manuels prévus | Couverture automatisée existante à examiner | Écart ou dépendance |
|---|---|---|---|---|
| RB-01 | Accès sans session | TC-AUTH-001, TC-AUTH-002 ; accès anonyme à créer | `BanqueApplicationTest`, Playwright connexion incorrecte | Session expirée / déconnexion à détailler |
| RB-02 | Accès au compte d'autrui | TC-CPT-001, TC-SEC-001 à adapter ; historique et source d'autrui à créer | `BanqueApplicationTest`, `VirementServiceTest`, `RepriseTest` | Détail administrateur disponible ; route de détail client non implémentée. Distinguer historique et compte source |
| RB-03 | Client accède à l'admin | TC-SEC-002, TC-ADM-001 | `AdminTest`, Playwright admin | Tester refus direct API et UI séparément |
| RB-04 | Montant invalide | TC-VIR-003 ; limites décimales à détailler | `VirementServiceTest` | Compléter cas API et erreurs UI |
| RB-05 | Comptes identiques, inexistants ou inactifs | TC-VIR-004, TC-VIR-006 ; destination inexistante à créer | `VirementServiceTest` | Détailler tous les cas |
| RB-06 | Solde insuffisant | TC-VIR-002 | `VirementServiceTest` | Vérifier également historique et destination |
| RB-07 | Dépassement plafond | TC-VIR-005 | `VirementServiceTest` pour une valeur supérieure | Solde suffisant non fourni par défaut ; jeu de données à préparer |
| RB-08 | Solde incohérent | TC-VIR-001, TC-VIR-002 | `VirementServiceTest`, `PersistenceTest` | Pannes injectées avant insertion et au moment de l’audit couvertes ; panne réelle et autres fenêtres à tester |
| RB-09 | Double exécution / clé réutilisée | TC-VIR-007, TC-VIR-008 ; reprise à créer | `VirementServiceTest`, `RepriseTest`, `PersistenceTest`, Playwright reprise | Simuler réponse réseau perdue et reprise après fermeture complète |
| RB-10 | Historique incorrect / exposé | TC-VIR-001 ; historique des deux clients à créer | `VirementServiceTest`, Playwright | Vérifier date, statut et accès côté destinataire |
| RB-11 | Compte désactivé utilisable | TC-VIR-006, TC-ADM-001 ; historique désactivé à créer | `VirementServiceTest`, `AdminTest`, Playwright admin | Vérifier émission, réception et consultation historique séparément |
| RB-12 | Audit incomplet / fuite de secret | TC-LOG-001 ; succès, échecs et redémarrage à créer | `AuditTest`, `AdminTest`, `PersistenceTest` | Couverture partielle connue ; requêtes rejetées avant contrôleur pas toutes tracées |
| RB-13 | Découvert par concurrence | TC-VIR-009 ; même clé simultanée à créer | `VirementServiceTest` | Virements opposés entre auteurs testés ; multi-instance et charge restent à tester |

## Scénarios supplémentaires à rédiger
- **TC-REP-001 (P0)** : préparer une demande, se reconnecter dans un second navigateur, retrouver puis confirmer ; vérifier un seul débit et un seul crédit. Playwright couvre déjà une partie ; l'exécution manuelle reste à faire.
- **TC-REP-002 (P0)** : simuler une réponse perdue après confirmation, reprendre et vérifier une seule opération. Prévoir un moyen fiable de provoquer la coupure après traitement, sans supposer le résultat.
- **TC-PER-001 (P1)** : sur instance isolée, vérifier après redémarrage soldes, historique, demande en attente et journal. `PersistenceTest` couvre une partie côté backend.
- **TC-SEC-003 (P0)** : client A tente de lire l'historique du compte B et d'émettre depuis ce compte ; aucune donnée ni opération non autorisée.

Statut initial de ces scénarios manuels : **Non exécuté**.
