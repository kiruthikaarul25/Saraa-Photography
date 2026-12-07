const { test, expect } = require('@playwright/test');

test('website responds and renders a page', async ({ page }) => {
  const response = await page.goto('/');
  expect(response, 'No HTTP response. Is the Spring Boot server running?').not.toBeNull();
  expect(response.status()).toBeLessThan(500);
  await expect(page.locator('body')).toBeVisible();
});

test('page has no uncaught page errors', async ({ page }) => {
  const errors = [];
  page.on('pageerror', error => errors.push(error.message));
  await page.goto('/');
  expect(errors).toEqual([]);
});
