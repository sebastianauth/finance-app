import { test, expect } from '@playwright/test';

test('shows wealth table and chart', async ({ page }) => {
  await page.route('**/api/wealth', route => route.fulfill({
    status: 200,
    contentType: 'application/json',
    body: JSON.stringify([
      { date: '2023-08-01', amount: '5269.00', currency: 'EUR' },
      { date: '2023-08-06', amount: '5521.00', currency: 'EUR' }
    ])
  }));

  await page.goto('/');
  await expect(page.getByRole('heading', { name: 'Wealth Overview' })).toBeVisible();
  await expect(page.getByRole('columnheader', { name: 'Date' })).toBeVisible();
  await expect(page.getByRole('columnheader', { name: 'Amount' })).toBeVisible();
  await expect(page.getByRole('table')).toBeVisible();
  await expect(page.getByRole('img', { name: /Wealth over time/ })).toBeVisible();
  await expect(page.locator('.trend-line')).toBeVisible();
  await expect(page.getByRole('cell', { name: '1.8.2023' })).toBeVisible();
  await expect(page.locator('.wealth-line')).toBeVisible();
});

test('shows loading state while wealth data is pending', async ({ page }) => {
  await page.route('**/api/wealth', async route => {
    await new Promise(resolve => setTimeout(resolve, 300));
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: '[]'
    });
  });

  await page.goto('/', { waitUntil: 'domcontentloaded' });
  await expect(page.getByRole('status')).toContainText('Loading wealth data...');
});

test('shows an error state when wealth data is unavailable', async ({ page }) => {
  await page.route('**/api/wealth', route => route.fulfill({
    status: 503,
    contentType: 'application/json',
    body: '{}'
  }));

  await page.goto('/');
  await expect(page.getByRole('alert')).toContainText('Wealth data is currently unavailable.');
});
