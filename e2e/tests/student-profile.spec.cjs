const { test, expect } = require('@playwright/test');
const {
  APP_BASE_URL,
  appFetch,
  appUrl,
  createStudentInternship,
  deleteInternshipsBySubject,
  gotoApp,
  loginAs,
  rejectInvalidLogin,
  trackPageErrors
} = require('./helpers.cjs');

test('student can manage only their profile data and keep the theme preference', async ({ page, request }) => {
  const subject = `E2E student profile ${Date.now()}`;
  const pageErrors = trackPageErrors(page);
  let studentId;

  try {
    const unauthenticatedApi = await request.get(`${APP_BASE_URL}/api/conventions`);
    expect(unauthenticatedApi.status()).toBe(401);
    await rejectInvalidLogin(page);
    await loginAs(page, 'student', 'student123');

    await gotoApp(page, '/app/profile');
    await expect(page.getByRole('heading', { name: 'My profile' })).toBeVisible();
    await expect(page.getByRole('heading', { name: 'Mohamed Trabelsi' })).toBeVisible();

    const initialTheme = await page.locator('html').getAttribute('data-theme');
    const expectedTheme = initialTheme === 'dark' ? 'light' : 'dark';
    await page.getByRole('button', { name: /Switch to (light|dark) theme/ }).click();
    await expect(page.locator('html')).toHaveAttribute('data-theme', expectedTheme);
    await page.reload();
    await expect(page.locator('html')).toHaveAttribute('data-theme', expectedTheme);

    await createStudentInternship(page, subject);
    await gotoApp(page, '/app/profile');
    await expect(page.getByRole('link', { name: subject, exact: true })).toBeVisible();

    const ownInternships = await appFetch(page, '/api/conventions');
    expect(ownInternships.status).toBe(200);
    const created = ownInternships.json.find((item) => item.subject === subject);
    expect(created).toBeTruthy();
    studentId = created.studentId;
    expect(ownInternships.json.every((item) => item.studentId === studentId)).toBeTruthy();

    await page.context().clearCookies();
    await loginAs(page, 'admin', 'admin123');
    const allInternships = await appFetch(page, '/api/conventions');
    expect(allInternships.status).toBe(200);
    const otherStudentInternship = allInternships.json.find((item) => item.studentId !== studentId);
    expect(otherStudentInternship).toBeTruthy();

    await page.context().clearCookies();
    await loginAs(page, 'student', 'student123');
    const forbiddenDetails = await page.goto(appUrl(`/app/internships/${otherStudentInternship.id}`));
    expect(forbiddenDetails.status()).toBe(404);

    for (const width of [390, 760, 900, 901, 1280]) {
      await page.setViewportSize({ width, height: 844 });
      await gotoApp(page, '/app/profile');
      const layout = await page.evaluate(() => ({
        columns: getComputedStyle(document.querySelector('.profile-grid')).gridTemplateColumns,
        hasHorizontalOverflow: document.documentElement.scrollWidth > window.innerWidth
      }));
      expect(layout.columns.trim().split(/\s+/)).toHaveLength(width <= 900 ? 1 : 2);
      expect(layout.hasHorizontalOverflow).toBe(false);
    }

    expect(pageErrors).toEqual([]);
  } finally {
    await deleteInternshipsBySubject(page, subject);
  }
});
