import type { Options } from 'k6/options';

import { browser } from 'k6/browser';
import { check } from 'k6';

export const options: Options = {
	scenarios: {
		ui: {
			executor: 'shared-iterations',
			vus: 10,
			iterations: 30,
			options: {
				browser: {
					type: 'chromium'
				}
			}
		}
	},
	thresholds: {
		checks: ['rate==1.0']
	}
};

export default async function () {
	const page = await browser.newPage();

	try {
		await page.goto('http://pawserver.it.itba.edu.ar/paw-2024b-08/login');

		await page.locator('input[name="email"]').fill('test.admin@itba.edu.ar');
		await page.locator('input[name="password"]').fill('test.admin');

		await page.waitForLoadState();

		await page.locator('button[type="submit"]').click();

		await page.waitForLoadState();

		await page.locator('nav a[href="/paw-2024b-08/user/test.admin"]').click();

		await page.waitForLoadState();

		const username = await page
			.locator('.profile-content div:has(input[type="file"]) h1')
			.textContent();

		check(username?.trim(), {
			'The username matches': (t) => t === 'test.admin'
		});
	} finally {
		await page.close();
	}
}
