import { expect, test } from '@playwright/test';
import * as MockAPI from './api.mocks';

test('home page loads a list of threads', async ({ page }) => {
	MockAPI.mockThreadList(page);
	MockAPI.mockThreads(page);
	MockAPI.mockThreadMetadata(page);
	MockAPI.mockUsers(page);
	MockAPI.mockImages(page);

	await page.goto('/');

	await expect(page.locator('div.thread').first()).toBeInViewport();
	await expect(page.locator('div.thread a')).toHaveAttribute('href', '*/threads/1');
});
