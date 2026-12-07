const { defineConfig } = require('@playwright/test');

module.exports = defineConfig({
  testDir: './tests',
  reporter: [['list'], ['html', { outputFolder: 'reports/playwright-html', open: 'never' }]],
  use: {
    baseURL: process.env.BASE_URL || 'http://localhost:8765',
    browserName: 'chromium',
    headless: true,
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure'
  }
});
