import type { Page } from '@playwright/test';
import type {
	Answer,
	Paginated,
	Report,
	ResourceLink,
	Resources,
	Thread,
	ThreadMetadata,
	User
} from '../src/lib/types/api';

import { version } from '$app/environment';

export async function mockImages(page: Page) {
	await page.route('*/**/api/images/*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		await route.fulfill({
			path: `../static/cached/favicon.png?v=${version}`
		});
	});
}

export async function mockTopUserList(page: Page) {
	await page.route('*/**/api/users\\?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const url = new URL(route.request().url());
		const limit = Number(url.searchParams.get('limit')) || 3;

		if (Number.isNaN(limit) || limit < 1) {
			throw new Error('Invalid limit parameter');
		}

		const results = new Array(limit)
			.fill(null)
			.map((_, i) => `/api/users/user${i + 1}`) as ResourceLink<'users'>[];

		const json: ResourceLink<'users'>[] = results;

		await route.fulfill({ json });
	});
}

export async function mockUsers(page: Page) {
	await page.route('*/**/api/users/*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const username = route.request().url().split('/').pop();

		const json: User = {
			email: `${username}@itba.edu.ar`,
			language: 'es',
			rank: 1,
			roles: ['USER'],
			image: '/api/images/1'
		};

		await route.fulfill({ json });
	});
}

export async function mockThreadList(page: Page) {
	await page.route('*/**/api/threads\\?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const url = new URL(route.request().url());
		const start = Number(url.searchParams.get('start')) || 0;
		const limit = Number(url.searchParams.get('limit'));

		if (start < 0) {
			throw new Error('Invalid start parameter');
		}

		if (Number.isNaN(limit) || limit < 1) {
			throw new Error('Invalid limit parameter');
		}

		const results = new Array(limit)
			.fill(null)
			.map((_, i) => `/api/threads/${start + i + 1}`) as ResourceLink<'threads'>[];

		const json: Paginated<'threads'> = {
			_links: {
				prev:
					start > 0 ? `/api/threads?start=${Math.max(start - limit, 0)}&limit=${limit}` : undefined,
				next: `/api/threads?start=${start}&limit=${limit}`
			},
			start,
			limit,
			size: results.length,
			results
		};

		await route.fulfill({ json });
	});
}

export async function mockThreads(page: Page) {
	await page.route('*/**/api/threads/[^/]+', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const id = Number(route.request().url().split('/').pop());

		const json: Thread = {
			id,
			title: `Thread ${id}`,
			body: `Body ${id}`,
			created_at: new Date().toISOString(),
			meta: `/api/threads/${id}/metadata`,
			user: '/api/users/user',
			correct: '/api/answers/1',
			images: [],
			tags: []
		};

		await route.fulfill({ json });
	});
}

export async function mockThreadMetadata(page: Page) {
	await page.route('*/**/api/threads/*/metadata', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const json: ThreadMetadata = {
			answers: 0,
			closed: false
		};

		await route.fulfill({ json });
	});
}

export async function mockThreadAnswers(page: Page) {
	await page.route('*/**/api/threads/*/answers?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const url = new URL(route.request().url());
		const start = Number(url.searchParams.get('start')) || 0;
		const limit = Number(url.searchParams.get('limit'));

		if (start < 0) {
			throw new Error('Invalid start parameter');
		}

		if (Number.isNaN(limit) || limit < 1) {
			throw new Error('Invalid limit parameter');
		}

		const results = new Array(limit)
			.fill(null)
			.map((_, i) => `/api/answers/${start + i + 1}`) as ResourceLink<'answers'>[];

		const json: Paginated<'answers'> = {
			_links: {
				prev:
					start > 0 ? `/api/answers?start=${Math.max(start - limit, 0)}&limit=${limit}` : undefined,
				next: `/api/answers?start=${start}&limit=${limit}`
			},
			start,
			limit,
			size: results.length,
			results
		};

		await route.fulfill({ json });
	});
}

export async function mockAnswers(page: Page) {
	await page.route('*/**/api/answers/[^/]+', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const id = Number(route.request().url().split('/').pop());

		const json: Answer = {
			id,
			body: `Answer ${id}`,
			created_at: new Date().toISOString(),
			meta: `/api/answers/${id}/metadata`,
			user: '/api/users/user',
			parent: '/api/threads/1',
			images: []
		};

		await route.fulfill({ json });
	});
}

export async function mockAnswerMetadata(page: Page) {
	await page.route('*/**/api/answers/*/metadata', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const json = {
			votes: 0
		};

		await route.fulfill({ json });
	});
}

export async function mockAnswerAnswers(page: Page) {
	await page.route('*/**/api/answers/*/answers?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const url = new URL(route.request().url());
		const start = Number(url.searchParams.get('start')) || 0;
		const limit = Number(url.searchParams.get('limit'));

		if (start < 0) {
			throw new Error('Invalid start parameter');
		}

		if (Number.isNaN(limit) || limit < 1) {
			throw new Error('Invalid limit parameter');
		}

		const results = new Array(limit)
			.fill(null)
			.map((_, i) => `/api/answers/${start + i + 1}`) as ResourceLink<'answers'>[];

		const json: Paginated<'answers'> = {
			_links: {
				prev:
					start > 0 ? `/api/answers?start=${Math.max(start - limit, 0)}&limit=${limit}` : undefined,
				next: `/api/answers?start=${start}&limit=${limit}`
			},
			start,
			limit,
			size: results.length,
			results
		};

		await route.fulfill({ json });
	});
}

export async function mockArticles(page: Page) {
	await page.route('*/**/api/articles/[^/]+', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const id = Number(route.request().url().split('/').pop());

		const json = {
			id,
			title: `Article ${id}`,
			body: `Body ${id}`,
			created_at: new Date().toISOString(),
			meta: `/api/articles/${id}/metadata`,
			user: '/api/users/user',
			images: []
		};

		await route.fulfill({ json });
	});
}

export async function mockCommunityList(page: Page) {
	await page.route('*/**/api/communities\\?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const url = new URL(route.request().url());
		const start = Number(url.searchParams.get('start')) || 0;
		const limit = Number(url.searchParams.get('limit'));

		if (start < 0) {
			throw new Error('Invalid start parameter');
		}

		if (Number.isNaN(limit) || limit < 1) {
			throw new Error('Invalid limit parameter');
		}

		const results = new Array(limit)
			.fill(null)
			.map((_, i) => `/api/communities/${start + i + 1}`) as ResourceLink<'communities'>[];

		const json = {
			_links: {
				prev:
					start > 0
						? `/api/communities?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/communities?start=${start}&limit=${limit}`
			},
			start,
			limit,
			size: results.length,
			results
		};

		await route.fulfill({ json });
	});
}

export async function mockCommunities(page: Page) {
	await page.route('*/**/api/communities/[^/]+', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const id = Number(route.request().url().split('/').pop());

		const json = {
			id,
			name: `itba-${id}`,
			description: `Description ${id}`,
			created_at: new Date().toISOString(),
			meta: `/api/communities/${id}/metadata`,
			images: []
		};

		await route.fulfill({ json });
	});
}

export async function mockCommunityMetadata(page: Page) {
	await page.route('*/**/api/communities/*/metadata', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const json = {
			threads: 10,
			articles: 10,
			users: 10
		};

		await route.fulfill({ json });
	});
}

export async function mockCommunityThreadList(page: Page) {
	await page.route('*/**/api/communities/*/threads\\?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const url = new URL(route.request().url());
		const start = Number(url.searchParams.get('start')) || 0;
		const limit = Number(url.searchParams.get('limit'));

		if (start < 0) {
			throw new Error('Invalid start parameter');
		}

		if (Number.isNaN(limit) || limit < 1) {
			throw new Error('Invalid limit parameter');
		}

		const name = route
			.request()
			.url()
			.match(/\/communities\/([^/])\//)?.[1] as string;

		const results = new Array(limit)
			.fill(null)
			.map((_, i) => `/api/threads/${start + i + 1}`) as ResourceLink<'threads'>[];

		const json: Paginated<'threads'> = {
			_links: {
				prev:
					start > 0
						? `/api/communities/${name}/threads?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/communities/${name}/threads?start=${start}&limit=${limit}`
			},
			start,
			limit,
			size: results.length,
			results
		};

		await route.fulfill({ json });
	});
}

export async function mockCommunityArticleList(page: Page) {
	await page.route('*/**/api/communities/*/articles\\?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const url = new URL(route.request().url());
		const start = Number(url.searchParams.get('start')) || 0;
		const limit = Number(url.searchParams.get('limit'));

		if (start < 0) {
			throw new Error('Invalid start parameter');
		}

		if (Number.isNaN(limit) || limit < 1) {
			throw new Error('Invalid limit parameter');
		}

		const name = route
			.request()
			.url()
			.match(/\/communities\/([^/]+)\//)?.[1] as string;

		const results = new Array(limit)
			.fill(null)
			.map((_, i) => `/api/articles/${start + i + 1}`) as ResourceLink<'articles'>[];

		const json = {
			_links: {
				prev:
					start > 0
						? `/api/communities/${name}/articles?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/communities/${name}/articles?start=${start}&limit=${limit}`
			},
			start,
			limit,
			size: results.length,
			results
		};

		await route.fulfill({ json });
	});
}

export async function mockSubscriptionCheck(page: Page) {
	await page.route('*/**/api/communities/*/subscriptions', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		await route.fulfill({ status: 204 });
	});
}

/**
 * @deprecated The search feature was merged into the /threads endpoint.
 */
export async function mockSearchThreads(page: Page) {
	await page.route('*/**/api/threads\\?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const json: ResourceLink<'threads'>[] = ['/api/threads/1', '/api/threads/2', '/api/threads/3'];

		await route.fulfill({ json });
	});
}

/**
 * @deprecated The search feature was merged into the /admins/users endpoint.
 */
export async function mockSearchUsers(page: Page) {
	await page.route('*/**/api/search/users\\?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const json: ResourceLink<'users'>[] = [
			'/api/users/user1',
			'/api/users/user2',
			'/api/users/user3'
		];

		await route.fulfill({ json });
	});
}

export async function mockReportList(page: Page) {
	await page.route('*/**/api/reports/*\\?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const url = new URL(route.request().url());
		const start = Number(url.searchParams.get('start')) || 0;
		const limit = Number(url.searchParams.get('limit'));

		if (start < 0) {
			throw new Error('Invalid start parameter');
		}

		if (Number.isNaN(limit) || limit < 1) {
			throw new Error('Invalid limit parameter');
		}

		type ReportsType = Extract<Resources, 'threads' | 'answers' | 'articles'>;
		const type = route
			.request()
			.url()
			.match(/\/reports\/([^/]+)\?/)?.[1] as ReportsType;

		const results = new Array(limit)
			.fill(null)
			.map((_, i) => `/api/reports/${type}/${start + i + 1}`) as ResourceLink<'reports'>[];

		const json: Paginated<'reports'> = {
			_links: {
				prev:
					start > 0
						? `/api/reports/${type}?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/reports/${type}?start=${start}&limit=${limit}`
			},
			start,
			limit,
			size: results.length,
			results
		};

		await route.fulfill({ json });
	});
}

export async function mockReports(page: Page) {
	await page.route('*/**/api/reports/*/*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const params = route.request().url().split('/');
		const id = Number(params.pop());
		const type = params.pop() as Extract<Resources, 'threads' | 'answers' | 'articles'>;

		const json: Report = {
			id,
			type,
			body: `Reason ${id}`,
			status: 'open',
			created_at: new Date().toISOString(),
			user: '/api/users/user',
			resource: `/api/${type}/1`
		};

		await route.fulfill({ json });
	});
}

export async function mockAdminUserList(page: Page) {
	await page.route('*/**/api/admins/users\\?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const url = new URL(route.request().url());
		const start = Number(url.searchParams.get('start')) || 0;
		const limit = Number(url.searchParams.get('limit'));

		if (start < 0) {
			throw new Error('Invalid start parameter');
		}

		if (Number.isNaN(limit) || limit < 1) {
			throw new Error('Invalid limit parameter');
		}

		const results = new Array(limit)
			.fill(null)
			.map((_, i) => `/api/users/user${start + i + 1}`) as ResourceLink<'users'>[];

		const json: Paginated<'users'> = {
			_links: {
				prev:
					start > 0
						? `/api/admin/users?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/admin/users?start=${start}&limit=${limit}`
			},
			start,
			limit,
			size: results.length,
			results
		};

		await route.fulfill({ json });
	});
}
