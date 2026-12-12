import { test, expect } from '@playwright/test';

async function login(page, email, password) {
  await page.goto('/');
  await page.getByLabel('Adresse e-mail').fill(email);
  await page.getByLabel('Mot de passe').fill(password);
  await page.getByRole('button',{name:'Se connecter'}).click();
}

test('connexion incorrecte refusée', async ({page}) => {
  await login(page,'client.a@example.test','mauvais');
  await expect(page.getByRole('alert')).toContainText('incorrect');
});

test('virement retrouvé sur un autre appareil et exécuté une seule fois', async ({page, browser}) => {
  await login(page,'client.a@example.test','DemoClient123!');
  await expect(page.getByRole('heading',{name:'Mes comptes'})).toBeVisible();
  await page.getByLabel('Compte à débiter').selectOption('1');
  await page.getByLabel('Numéro du compte destinataire').fill('3');
  await page.getByLabel('Montant en MAD').fill('100.00');
  await page.getByRole('button',{name:'Vérifier'}).click();
  await expect(page.getByText(/Demande : 100.00 MAD/)).toBeVisible();
  const context2=await browser.newContext();
  const second=await context2.newPage();
  try {
    await login(second,'client.a@example.test','DemoClient123!');
    await expect(second.getByText(/Demande : 100.00 MAD/)).toBeVisible();
    await second.getByRole('button',{name:'Confirmer / réessayer'}).click();
    await expect(second.getByText(/Virement effectué. Référence/).first()).toBeVisible();
    await page.reload();
    await expect(page.getByText(/Virement effectué. Référence/).first()).toBeVisible();
    await expect(page.getByText(/4[.\s\u202f\u00a0]?900,00/).first()).toBeVisible();
    await page.getByLabel('Choisir un compte').selectOption('1');
    await expect(page.locator('.history li')).toHaveCount(1);
    await page.getByRole('button',{name:'Clôturer'}).click();
    await expect(page.getByRole('button',{name:'Vérifier'})).toBeVisible();
  } finally { await context2.close(); }
});

test('administrateur consulte et désactive un compte', async ({page}) => {
  await login(page,'admin@example.test','DemoAdmin123!');
  await expect(page.getByRole('heading',{name:'Supervision'})).toBeVisible();
  const row=page.locator('.admin-row').filter({hasText:'n° 1'});
  await row.getByRole('button',{name:'Détail'}).click();
  await expect(page.getByRole('heading',{name:'Détail du compte n° 1'})).toBeVisible();
  await expect(page.getByLabel('Détail du compte')).toContainText('client.a@example.test');
  await page.getByRole('button',{name:'Fermer le détail'}).click();
  await row.getByRole('button',{name:'Désactiver'}).click();
  await page.getByRole('button',{name:'Confirmer',exact:true}).click();
  await expect(row).toContainText('DESACTIVE');
  await expect(page.getByText('STATUT_DESACTIVE', {exact:false}).first()).toBeVisible();
});

test('administrateur crée un client fictif qui peut se connecter', async ({page, browser}) => {
  await login(page,'admin@example.test','DemoAdmin123!');
  await expect(page.getByRole('heading',{name:'Supervision'})).toBeVisible();
  await page.getByLabel('Nom complet').fill('Client QA');
  await page.getByLabel('Adresse e-mail fictive (.test)').fill('client.qa@example.test');
  await page.getByLabel('Mot de passe de démonstration (12 caractères minimum)').fill('MotDePasse123!');
  await page.getByRole('button',{name:'Créer le client'}).click();
  await expect(page.getByRole('status')).toContainText('Client fictif créé');
  await expect(page.getByText('Client QA', {exact:true})).toBeVisible();
  const context=await browser.newContext();const other=await context.newPage();
  try {
    await login(other,'client.qa@example.test','MotDePasse123!');
    await expect(other.getByRole('heading',{name:'Mes comptes'})).toBeVisible();
    await expect(other.locator('.account').first()).toContainText('0,00');
    const row=page.locator('.admin-row').filter({has:page.getByText('Client QA',{exact:true})});
    await row.getByRole('button',{name:'Modifier'}).click();
    await page.getByLabel('Nom du client').fill('Client QA modifié');
    await page.getByRole('button',{name:'Enregistrer'}).click();
    const updated=page.locator('.admin-row').filter({has:page.getByText('Client QA modifié',{exact:true})});
    await expect(updated).toBeVisible();
    page.once('dialog',dialog=>dialog.accept());
    await updated.getByRole('button',{name:'Archiver'}).click();
    await expect(updated).toContainText('Archivé');
    await other.reload();
    await expect(other.getByRole('button',{name:'Se connecter'})).toBeVisible();
  } finally {await context.close();}
});

test('erreur réseau historique puis récupération sans opération supplémentaire', async ({page}) => {
  await login(page,'client.a@example.test','DemoClient123!');
  await expect(page.getByRole('heading',{name:'Mes comptes'})).toBeVisible();
  const pattern='**/api/accounts/*/transactions';
  await page.route(pattern, route=>route.abort('failed'));
  await page.getByLabel('Choisir un compte').selectOption('1');
  await expect(page.getByRole('alert')).toHaveText('Historique indisponible.');
  await page.unroute(pattern);
  await page.getByLabel('Choisir un compte').selectOption('');
  const reprise=page.waitForResponse(r=>r.url().includes('/api/accounts/1/transactions') && r.status()===200);
  await page.getByLabel('Choisir un compte').selectOption('1');
  await reprise;
  await expect(page.getByRole('alert')).toHaveCount(0);
});
