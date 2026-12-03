const { test, expect } = require('@playwright/test');
const {
  APP_BASE_URL,
  appUrl,
  deleteCompanyByName,
  deleteStudentByEmail,
  gotoApp,
  loginAs,
  rejectInvalidLogin,
  trackPageErrors
} = require('./helpers.cjs');

test('admin directory writes persist while teacher and student permissions stay restricted', async ({ page, request }) => {
  const email = `e2e-${Date.now()}@example.test`;
  const companyName = `E2E Partner ${Date.now()}`;
  const contactEmail = `e2e-contact-${Date.now()}@example.test`;
  const pageErrors = trackPageErrors(page);

  try {
    const unauthenticatedApi = await request.get(`${APP_BASE_URL}/api/conventions`);
    expect(unauthenticatedApi.status()).toBe(401);
    await rejectInvalidLogin(page);
    await loginAs(page, 'admin', 'admin123');

    await gotoApp(page, '/app/students/new');
    await page.locator('input[name="firstName"]').fill('E2E');
    await page.locator('input[name="lastName"]').fill('Tester');
    await page.locator('input[name="email"]').fill(email);
    await page.locator('input[name="program"]').fill('3BIS');
    await page.getByRole('button', { name: 'Save student' }).click();
    await expect(page).toHaveURL(/\/app\/students$/);

    const studentRow = page.getByRole('row').filter({ hasText: email });
    await expect(studentRow).toBeVisible();
    await page.reload();
    await expect(page.getByRole('row').filter({ hasText: email })).toBeVisible();

    await gotoApp(page, '/app/companies/new');
    await page.locator('input[name="name"]').fill(companyName);
    await page.locator('input[name="contactEmail"]').fill(contactEmail);
    await page.locator('input[name="address"]').fill('Tunis');
    await page.getByRole('button', { name: 'Save company' }).click();
    await expect(page).toHaveURL(/\/app\/companies$/);
    await expect(page.getByRole('row').filter({ hasText: companyName })).toBeVisible();
    await page.reload();
    await expect(page.getByRole('row').filter({ hasText: companyName })).toBeVisible();

    await page.context().clearCookies();
    await loginAs(page, 'teacher', 'teacher123');
    const teacherDirectory = await page.goto(appUrl('/app/students'));
    expect(teacherDirectory.status()).toBe(200);
    await expect(page.getByRole('row').filter({ hasText: email })).toBeVisible();
    await expect(page.getByRole('link', { name: 'Add student' })).toHaveCount(0);
    await gotoApp(page, '/app/companies');
    await expect(page.getByRole('row').filter({ hasText: companyName })).toBeVisible();
    expect((await page.goto(appUrl('/app/students/new'))).status()).toBe(403);
    expect((await page.goto(appUrl('/app/companies/new'))).status()).toBe(403);
    expect((await page.goto(appUrl('/app/internships/new'))).status()).toBe(403);

    await page.context().clearCookies();
    await loginAs(page, 'student', 'student123');
    expect((await page.goto(appUrl('/app/students'))).status()).toBe(403);
    expect((await page.goto(appUrl('/app/companies'))).status()).toBe(403);
    expect((await page.goto(appUrl('/app/profile'))).status()).toBe(200);
    expect((await page.goto(appUrl('/app/internships/new'))).status()).toBe(200);
    expect(pageErrors).toEqual([]);
  } finally {
    try {
      await deleteStudentByEmail(page, email);
    } finally {
      await deleteCompanyByName(page, companyName);
    }
  }
});
