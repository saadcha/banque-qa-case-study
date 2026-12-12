const { chromium } = require('@playwright/test');
(async()=>{
const browser=await chromium.launch({headless:true});
const ctx=await browser.newContext({viewport:{width:1440,height:1000},deviceScaleFactor:1});
const p=await ctx.newPage();p.setDefaultTimeout(30000);
const login=async(email,password)=>{await p.goto('http://127.0.0.1:5177/');await p.getByLabel('Adresse e-mail').fill(email);await p.getByLabel('Mot de passe').fill(password);await p.getByRole('button',{name:'Se connecter'}).click();};
await p.goto('http://127.0.0.1:5177/');await p.getByRole('heading',{name:'Se connecter'}).waitFor();await p.screenshot({path:'../docs/captures/01-connexion.png',fullPage:true});
await login('client.a@example.test','DemoClient123!');await p.getByRole('heading',{name:'Mes comptes'}).waitFor();await p.locator('.account').first().waitFor();await p.screenshot({path:'../docs/captures/02-espace-client.png',fullPage:true});
await p.getByLabel('Compte à débiter').selectOption('1');await p.getByLabel('Numéro du compte destinataire').fill('3');await p.getByLabel('Montant en MAD').fill('100.00');await p.getByRole('button',{name:'Vérifier'}).click();await p.getByRole('button',{name:'Confirmer / réessayer'}).click();await p.getByText(/Virement effectué. Référence/).first().waitFor();
await p.getByRole('button',{name:'Déconnexion'}).click();await p.getByLabel('Adresse e-mail').waitFor();await login('admin@example.test','DemoAdmin123!');await p.getByRole('heading',{name:'Supervision'}).waitFor();await p.locator('.admin-row').filter({hasText:'n° 1'}).getByRole('button',{name:'Détail'}).click();await p.getByRole('heading',{name:'Détail du compte n° 1'}).waitFor();await p.screenshot({path:'../docs/captures/03-detail-administrateur.png',fullPage:true});
await browser.close();console.log('Trois captures créées sur base mémoire isolée.');
})().catch(e=>{console.error(e);process.exit(1)});
