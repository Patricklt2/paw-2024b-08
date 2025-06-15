import type { Options } from 'k6/options';

import { browser } from 'k6/browser';
import { check } from 'k6';

export const options: Options = {
	scenarios: {
		ui: {
			executor: 'shared-iterations',
			vus: 10,
			iterations: 15,
			options: {
				browser: {
					type: 'chromium'
				}
			}
		}
	},
	thresholds: {
		checks: ['rate==1.0']
	},
	cloud: {
		distribution: {
			brazil: { loadZone: 'amazon:br:sao paulo', percent: 100 }
		}
	}
};

export default async function () {
	const page = await browser.newPage();

	try {
		await page.goto('http://pawserver.it.itba.edu.ar/paw-2024b-08');

		const logo = page.locator('nav a:has(img)');
		check(await logo.getAttribute('href'), {
			'logo href is correct': (href) => href === '/paw-2024b-08'
		});

		const link = page.locator('a:has(article):first-child');
		const title = (await page.locator('a:has(article):first-child h3').textContent())?.trim();

		const href = await link.getAttribute('href');
		check(href, {
			'article link is correct': (h) => h?.startsWith('/paw-2024b-08/thread/') ?? false
		});

		await page.goto(`http://pawserver.it.itba.edu.ar${href}`);

		const articleTitle = page.locator('h3');
		check((await articleTitle.textContent())?.trim(), {
			'article has a title': (t) => !!t,
			'article title is consistent': (t) => t === title
		});
	} finally {
		await page.close();
	}
}
