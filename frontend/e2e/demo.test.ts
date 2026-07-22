import { expect, test } from '@playwright/test';
import * as MockAPI from './api.mocks';

test.skip('home page loads a list of threads', async ({ page }) => {
	MockAPI.mockRoot(page);
	MockAPI.mockThreadList(page);
	MockAPI.mockThreads(page);
	MockAPI.mockThreadMetadata(page);
	MockAPI.mockUsers(page);
	MockAPI.mockImages(page);

	await page.goto('/');
	await page.waitForLoadState('domcontentloaded');

	const thread = page.locator('[data-testid="preview-test"]').first();

	await expect(thread).toBeInViewport();
	await expect(thread).toHaveAttribute('href', '*/threads/1');
});
