const { expect } = require('@playwright/test');

const APP_BASE_URL = (process.env.STAGES_BASE_URL || 'http://localhost:8080/stages-app').replace(/\/$/, '');
const STATS_BASE_URL = (process.env.STATS_BASE_URL || 'http://localhost:8081').replace(/\/$/, '');

function appUrl(path) {
  return `${APP_BASE_URL}${path.startsWith('/') ? path : `/${path}`}`;
}

async function gotoApp(page, path) {
  return page.goto(appUrl(path));
}

async function loginAs(page, login, password) {
  await gotoApp(page, '/login');
  await page.getByLabel('Login').fill(login);
  await page.getByLabel('Password').fill(password);
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(page).toHaveURL(/\/dashboard$/);
}

async function rejectInvalidLogin(page) {
  await gotoApp(page, '/login');
  await page.getByLabel('Login').fill(`invalid-${Date.now()}`);
  await page.getByLabel('Password').fill('incorrect-password');
  await page.getByRole('button', { name: 'Sign in' }).click();
  await expect(page).toHaveURL(/\/login$/);
  await expect(page.getByRole('alert')).toContainText('Invalid credentials');
}

async function appFetch(page, path, init = {}) {
  return page.evaluate(async ({ url, requestOptions }) => {
    const response = await fetch(url, {
      ...requestOptions,
      credentials: 'same-origin'
    });
    const text = await response.text();
    let json = null;
    if (text) {
      try {
        json = JSON.parse(text);
      } catch {
        json = null;
      }
    }
    return { status: response.status, text, json };
  }, { url: appUrl(path), requestOptions: init });
}

async function createStudentInternship(page, subject) {
  await gotoApp(page, '/app/internships/new');
  await expect(page.getByRole('heading', { name: 'Create an internship' })).toBeVisible();
  await page.locator('input[name="subject"]').fill(subject);
  await page.locator('input[name="startDate"]').fill('2031-02-01');
  await page.locator('input[name="endDate"]').fill('2031-06-30');
  await page.locator('select[name="companyId"]').selectOption({ index: 1 });
  await page.getByRole('button', { name: 'Submit for review' }).click();

  await expect(page).toHaveURL(/\/app\/internships$/);
  const row = page.getByRole('row').filter({ hasText: subject });
  await expect(row).toBeVisible();
  const href = await row.getByRole('link', { name: subject, exact: true }).getAttribute('href');
  const id = Number(href.split('/').pop());
  expect(Number.isInteger(id)).toBeTruthy();
  return id;
}

async function deleteInternshipsBySubject(page, subject) {
  await page.context().clearCookies();
  await loginAs(page, 'admin', 'admin123');

  const list = await appFetch(page, '/api/conventions');
  expect(list.status).toBe(200);
  const matches = list.json.filter((item) => item.subject === subject);
  for (const item of matches) {
    const result = await appFetch(page, `/api/conventions/${item.id}`, { method: 'DELETE' });
    expect(result.status).toBe(204);
  }
}

async function deleteStudentByEmail(page, email) {
  await page.context().clearCookies();
  await loginAs(page, 'admin', 'admin123');
  await gotoApp(page, '/app/students');

  const row = page.getByRole('row').filter({ hasText: email });
  if (await row.count()) {
    page.once('dialog', (dialog) => dialog.accept());
    await row.getByRole('button', { name: 'Delete' }).click();
    await expect(row).toHaveCount(0);
  }
}

async function deleteCompanyByName(page, name) {
  await page.context().clearCookies();
  await loginAs(page, 'admin', 'admin123');
  await gotoApp(page, '/app/companies');

  const row = page.getByRole('row').filter({ hasText: name });
  if (await row.count()) {
    page.once('dialog', (dialog) => dialog.accept());
    await row.getByRole('button', { name: 'Delete' }).click();
    await expect(row).toHaveCount(0);
  }
}

function trackPageErrors(page) {
  const errors = [];
  page.on('pageerror', (error) => errors.push(error.message));
  return errors;
}

module.exports = {
  APP_BASE_URL,
  STATS_BASE_URL,
  appFetch,
  appUrl,
  createStudentInternship,
  deleteCompanyByName,
  deleteInternshipsBySubject,
  deleteStudentByEmail,
  gotoApp,
  loginAs,
  rejectInvalidLogin,
  trackPageErrors
};
