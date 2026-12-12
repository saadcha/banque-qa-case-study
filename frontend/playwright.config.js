import { defineConfig } from '@playwright/test';
export default defineConfig({
  testDir: './e2e', fullyParallel: false, workers: 1, retries: 0,
  reporter: 'list', timeout: 45000,
  use: { baseURL:'http://127.0.0.1:5174', trace:'retain-on-failure', screenshot:'only-on-failure',
    ...(process.env.E2E_CHROME ? { launchOptions: { executablePath:process.env.E2E_CHROME, args:['--no-sandbox','--disable-dev-shm-usage'] } } : {}) },
  webServer: [
    { command:'cd ../backend && mvn -q spring-boot:run -Dspring-boot.run.arguments="--server.port=8082 --spring.datasource.url=jdbc:h2:mem:e2e;DB_CLOSE_DELAY=-1 --spring.jpa.hibernate.ddl-auto=create-drop"', url:'http://127.0.0.1:8082/api/health', timeout:180000, reuseExistingServer:false },
    { command:'API_PROXY_TARGET=http://127.0.0.1:8082 npm run dev -- --port 5174 --strictPort', url:'http://127.0.0.1:5174', timeout:60000, reuseExistingServer:false }
  ]
});
