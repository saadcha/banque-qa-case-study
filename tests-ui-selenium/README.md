# Selenium Java — banque fictive

Trois tests JUnit/Selenium : connexion refusée, consultation admin du détail d'un compte et virement client suivi de l'historique. Le dernier modifie la base : utiliser **une base H2 mémoire neuve et isolée**, jamais la base de campagne. Les tests supposent le jeu de données de démonstration et des ports libres. Relancer avec une nouvelle base vide à chaque exécution.

Prérequis : Java 21, Maven, Node.js 20+, Chrome/Chromium et ChromeDriver compatibles. Les variables `CHROME_BINARY` et `CHROMEDRIVER_PATH` peuvent indiquer les exécutables ; sinon Selenium Manager cherche les versions compatibles.

Dans trois terminaux :

```sh
cd backend
BANQUE_DB_URL='jdbc:h2:mem:selenium;DB_CLOSE_DELAY=-1' mvn spring-boot:run -Dspring-boot.run.arguments='--server.port=8086'
```
```sh
cd frontend
npm ci
API_PROXY_TARGET=http://127.0.0.1:8086 npm run dev -- --port 5176 --strictPort
```
```sh
cd tests-ui-selenium
SELENIUM_BASE_URL=http://127.0.0.1:5176 mvn test
```

Les captures d'écran d'échec sont enregistrées dans `target/screenshots/` et les rapports JUnit dans `target/surefire-reports/`. La CI les conserve comme artefacts en cas d'échec. Les tests utilisent un navigateur séparé pour chaque cas ; le scénario de virement suppose qu'aucun autre test ne modifie la base utilisée.
