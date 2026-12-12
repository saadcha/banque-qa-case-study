# Fiche d’entretien — Projet Banque fictive Dev + QA

> **Mode d’emploi :** cette fiche est un support à adapter à ton expérience réelle. Le projet a été construit avec l’aide d’un assistant IA. Ne présente pas comme un travail effectué seul, une campagne manuelle exécutée ou une anomalie que tu aurais toi-même découverte si ce n’est pas le cas. Entraîne-toi sur le dépôt et les tests avant d’affirmer que tu maîtrises un outil ou une partie du code.

## Présentation courte — environ 45 secondes

> « J’ai choisi un projet de banque fictive pour pratiquer les risques QA d’une application transactionnelle. Le client peut consulter ses comptes et effectuer des virements internes, et un administrateur gère les clients et les comptes. J’ai retenu le dirham et un plafond fictif de 10 000 MAD. Avec l’aide d’un assistant IA pour la réalisation et l’automatisation, nous avons préparé une stratégie de test basée sur les risques et des tests API et navigateur. La CI vérifie notamment l’idempotence, les autorisations et plusieurs parcours UI. La campagne de tests manuels reste à mener : je distingue donc ces résultats automatiques des futurs constats manuels. »

## Quel a été ton rôle ?

Formulation factuelle à adapter :

> « J’ai défini l’objectif de portfolio QA, demandé un frontend React séparé, validé la devise MAD et le plafond fictif, puis demandé les fonctionnalités et les tests à approfondir. J’ai utilisé un assistant IA pour construire le code, la documentation, les automatisations et les opérations Git/GitHub. Mon objectif est maintenant de comprendre et d’exécuter les tests, réaliser la campagne manuelle et expliquer les résultats. »

Ne dis « j’ai écrit / exécuté / trouvé seul » que pour ce que tu as effectivement fait. L’assistance IA n’enlève pas l’intérêt pédagogique, mais il faut pouvoir expliquer les choix et limites.

## Quelle stratégie de test ?

1. **Identifier les risques P0** : double débit, découvert, perte de cohérence entre soldes et accès non autorisé.
2. **Déduire les tests des règles** : cas nominaux, limites à 0 et 10 000 MAD, valeurs invalides, rôle client/admin, demandes répétées et concurrence.
3. **Choisir les niveaux adaptés** : backend pour les invariants de transaction ; RestAssured/Postman pour HTTP, session et droits ; Playwright et Selenium pour quelques parcours complets.
4. **Isoler les données** : bases H2 en mémoire pour les tests automatisés ; base de campagne séparée pour les tests manuels.
5. **Conserver une preuve et son contexte** : résultat attendu et observé, version, environnement et captures sans secrets ; créer un rapport si une anomalie est confirmée.

Les cas manuels sont préparés mais pas encore exécutés. Les critères de sortie dans la stratégie sont des objectifs, non une validation acquise.

## Questions techniques probables

### Pourquoi tester l’idempotence ?
Une réponse peut être perdue après un traitement. Le client peut alors réessayer. Une même clé avec les mêmes données doit retourner le même résultat sans double débit ; avec des données différentes, le serveur répond 409. Les tests vérifient notamment le nombre d’opérations et les soldes. Cela ne prouve pas toutes les pannes réseau possibles.

### Pourquoi tester la concurrence ?
Deux demandes simultanées peuvent produire un découvert ou une incohérence si les contrôles et écritures ne sont pas protégés. Des tests avec des threads vérifient notamment des virements opposés, une course sur une clé et le solde final. Ils s’exécutent sur H2 en mémoire : ce n’est ni un test de charge ni une validation multi-instance.

### Comment la panne est-elle testée ?
Des tests injectent des exceptions à l’écriture du virement ou à l’audit, puis vérifient que les soldes et l’historique restent inchangés. Un test effectue ensuite une reprise avec la même clé. Ce ne sont pas de vraies coupures de base ou de réseau. Un test Playwright simule aussi un échec réseau pour l’affichage de l’historique.

### Pourquoi API et navigateur ?
L’API vérifie directement les statuts, les données et les droits, y compris des appels qu’un utilisateur ne voit pas dans l’interface. Les tests UI vérifient que les écrans et les composants travaillent ensemble. Une interface qui masque un bouton ne suffit pas à sécuriser l’API.

### Quelle différence entre Playwright et Selenium ici ?
Playwright exécute 5 parcours UI dont la récupération après une erreur réseau simulée. Selenium Java en exécute 3 : connexion refusée, détail d’un compte admin et virement/historique. Ce sont deux suites distinctes utilisant chacune une base mémoire isolée. Les connaître par leur nom ne suffit pas : relis et exécute les scénarios avant l’entretien.

### Pourquoi archivage plutôt que suppression ?
Pour conserver l’historique fictif, le client est désactivé plutôt qu’effacé ; l’archivage est refusé en présence d’un solde non nul ou d’une demande non clôturée. Il conserve notamment identité fictive, e-mail, empreinte du mot de passe, comptes, opérations et audit. Ce n’est pas un effacement RGPD. La réactivation n’est pas disponible.

### Quelles limites ?
- Pas de vraie banque, fonds ou données personnelles réelles ; aucune conformité réglementaire revendiquée.
- Audit non exhaustif, modifiable et dépendant de la base ; certaines erreurs avant contrôleur ne sont pas tracées.
- Tests de concurrence et pannes simulées limités ; pas de charge, coupure réelle ou validation multi-instance.
- Campagne manuelle et rapports d’anomalies produit encore à faire.

## Parler d’un incident sans inventer une anomalie produit

**Fait documenté :** la CI a échoué parce qu’un sélecteur Playwright ciblait plusieurs éléments. Le sélecteur a été rendu exact, puis la CI a réussi. C’est une correction d’automatisation, pas la preuve d’un défaut fonctionnel. Ne dis pas que tu l’as découvert ou corrigé personnellement si ce n’est pas le cas.

- [Run en échec](https://github.com/saadcha/banque-qa-case-study/actions/runs/48923446773)
- [Correction du sélecteur](https://github.com/saadcha/banque-qa-case-study/commit/29c91e31c39392793cf670d0626acf5241f2f971)
- [Run suivant réussi](https://github.com/saadcha/banque-qa-case-study/actions/runs/48923584480)

Si on te demande une anomalie fonctionnelle trouvée personnellement, réponds que la campagne manuelle est à venir tant qu’aucun constat réel n’est documenté. Tu pourras ensuite expliquer tes étapes, attendu, observé, sévérité et preuve à partir de ton rapport.

## Exemples de résultats à montrer

- [Run CI de référence](https://github.com/saadcha/banque-qa-case-study/actions/runs/48982911327) : **30 tests backend, 5 Playwright et 3 Selenium réussis**, compilation React réussie. Chiffres limités à ce run.
- [Exécution Newman locale](preuves/newman-execution.txt) : **27 requêtes, 34 assertions réussies**, base mémoire isolée ; la collection est dans `tests-api/`.
- [Captures de démonstration](captures/) : application réelle sur données fictives ; elles ne constituent pas un résultat de test manuel.
- [Stratégie](../qa-documentation/01-strategie-de-test.md), [plan](../qa-documentation/02-plan-de-test.md), [traçabilité](../qa-documentation/03-tracabilite.md) et [modèle d’anomalie](../qa-documentation/04-modele-rapport-bug.md).

## Préparation personnelle avant entretien

1. Lancer le projet sur une base fictive et réaliser un virement ; comparer solde et historique.
2. Exécuter une requête Postman et expliquer session, CSRF, statut HTTP et attendu.
3. Lire un test RestAssured et un test de concurrence ; expliquer ses assertions et limites.
4. Exécuter un scénario manuel puis documenter honnêtement son résultat.
5. Lire un test Selenium ou Playwright et expliquer pourquoi l’attente est nécessaire.
6. Vérifier la CI de la version présentée et s’exercer à expliquer ce qui a été réalisé avec assistance.
