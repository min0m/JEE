const { test, expect } = require('@playwright/test');
const {
  APP_BASE_URL,
  STATS_BASE_URL,
  appUrl,
  createStudentInternship,
  deleteInternshipsBySubject,
  gotoApp,
  loginAs,
  rejectInvalidLogin,
  trackPageErrors
} = require('./helpers.cjs');

test('student submission is reviewed by a teacher and reflected by the statistics service', async ({ page, request }) => {
  const subject = `E2E review ${Date.now()}`;
  const pageErrors = trackPageErrors(page);
  let rejectedBefore;

  try {
    const unauthenticatedApi = await request.get(`${APP_BASE_URL}/api/conventions`);
    expect(unauthenticatedApi.status()).toBe(401);
    await rejectInvalidLogin(page);

    const endpoints = [
      '/stats/conventions-par-statut',
      '/stats/by-status',
      '/stats/by-program',
      '/stats/by-program?status=APPROVED',
      '/stats/by-company',
      '/stats/approved-count'
    ];
    const responses = await Promise.all(endpoints.map((path) => request.get(`${STATS_BASE_URL}${path}`)));
    for (const response of responses) {
      expect(response.status()).toBe(200);
      expect(await response.json()).toEqual(expect.any(Object));
    }

    const initialStatusResponse = await request.get(`${STATS_BASE_URL}/stats/conventions-par-statut`);
    const initialStatusCounts = await initialStatusResponse.json();
    rejectedBefore = Number(initialStatusCounts.REJECTED || 0);

    await loginAs(page, 'student', 'student123');
    const internshipId = await createStudentInternship(page, subject);
    await expect(page.getByRole('link', { name: subject, exact: true })).toBeVisible();

    await page.context().clearCookies();
    await loginAs(page, 'teacher', 'teacher123');
    await gotoApp(page, `/app/internships/${internshipId}`);
    await expect(page.getByRole('button', { name: 'Reject request' })).toBeVisible();
    page.once('dialog', (dialog) => dialog.accept());
    await page.getByRole('button', { name: 'Reject request' }).click();
    await expect(page).toHaveURL(new RegExp(`/app/internships/${internshipId}$`));
    await expect(page.getByText('REJECTED', { exact: true })).toBeVisible();

    const updatedStatusResponse = await request.get(`${STATS_BASE_URL}/stats/conventions-par-statut`);
    expect(updatedStatusResponse.status()).toBe(200);
    const updatedStatusCounts = await updatedStatusResponse.json();
    expect(updatedStatusCounts.REJECTED).toBe(rejectedBefore + 1);

    await page.context().clearCookies();
    await loginAs(page, 'student', 'student123');
    await gotoApp(page, '/app/profile');
    await expect(page.getByRole('link', { name: subject, exact: true })).toBeVisible();
    await expect(page.getByText('REJECTED', { exact: true })).toBeVisible();
    expect(pageErrors).toEqual([]);
  } finally {
    await deleteInternshipsBySubject(page, subject);
    if (rejectedBefore !== undefined) {
      const restored = await request.get(`${STATS_BASE_URL}/stats/conventions-par-statut`);
      expect(restored.status()).toBe(200);
      expect((await restored.json()).REJECTED).toBe(rejectedBefore);
    }
  }
});
