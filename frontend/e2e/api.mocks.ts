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

export async function mockImages(page: Page) {
	await page.route('*/**/api/v1/images/*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		await route.fulfill({
			path: '../static/cached/favicon.png'
		});
	});
}

export async function mockTopUserList(page: Page) {
	await page.route('*/**/api/v1/users\\?*', async (route) => {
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
			.map((_, i) => `/api/v1/users/user${i + 1}`) as ResourceLink<'users'>[];

		const json: ResourceLink<'users'>[] = results;

		await route.fulfill({ json });
	});
}

export async function mockUsers(page: Page) {
	await page.route('*/**/api/v1/users/*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const username = route.request().url().split('/').pop();

		const json: User = {
			email: `${username}@itba.edu.ar`,
			language: 'es',
			rank: 1,
			roles: ['USER'],
			image: '/api/v1/images/1'
		};

		await route.fulfill({ json });
	});
}

export async function mockThreadList(page: Page) {
	await page.route('*/**/api/v1/threads\\?*', async (route) => {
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
			.map((_, i) => `/api/v1/threads/${start + i + 1}`) as ResourceLink<'threads'>[];

		const json: Paginated<'threads'> = {
			_links: {
				prev:
					start > 0
						? `/api/v1/threads?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/v1/threads?start=${start}&limit=${limit}`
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
	await page.route('*/**/api/v1/threads/[^/]+', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const id = Number(route.request().url().split('/').pop());

		const json: Thread = {
			id,
			title: `Thread ${id}`,
			body: `Body ${id}`,
			created_at: new Date().toISOString(),
			meta: `/api/v1/threads/${id}/metadata`,
			user: '/api/v1/users/user',
			correct: '/api/v1/answers/1',
			images: [],
			tags: []
		};

		await route.fulfill({ json });
	});
}

export async function mockThreadMetadata(page: Page) {
	await page.route('*/**/api/v1/threads/*/metadata', async (route) => {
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
	await page.route('*/**/api/v1/threads/*/answers?*', async (route) => {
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
			.map((_, i) => `/api/v1/answers/${start + i + 1}`) as ResourceLink<'answers'>[];

		const json: Paginated<'answers'> = {
			_links: {
				prev:
					start > 0
						? `/api/v1/answers?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/v1/answers?start=${start}&limit=${limit}`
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
	await page.route('*/**/api/v1/answers/[^/]+', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const id = Number(route.request().url().split('/').pop());

		const json: Answer = {
			id,
			body: `Answer ${id}`,
			created_at: new Date().toISOString(),
			meta: `/api/v1/answers/${id}/metadata`,
			user: '/api/v1/users/user',
			images: []
		};

		await route.fulfill({ json });
	});
}

export async function mockAnswerMetadata(page: Page) {
	await page.route('*/**/api/v1/answers/*/metadata', async (route) => {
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
	await page.route('*/**/api/v1/answers/*/answers?*', async (route) => {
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
			.map((_, i) => `/api/v1/answers/${start + i + 1}`) as ResourceLink<'answers'>[];

		const json: Paginated<'answers'> = {
			_links: {
				prev:
					start > 0
						? `/api/v1/answers?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/v1/answers?start=${start}&limit=${limit}`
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
	await page.route('*/**/api/v1/articles/[^/]+', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const id = Number(route.request().url().split('/').pop());

		const json = {
			id,
			title: `Article ${id}`,
			body: `Body ${id}`,
			created_at: new Date().toISOString(),
			meta: `/api/v1/articles/${id}/metadata`,
			user: '/api/v1/users/user',
			images: []
		};

		await route.fulfill({ json });
	});
}

export async function mockCommunityList(page: Page) {
	await page.route('*/**/api/v1/communities\\?*', async (route) => {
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
			.map((_, i) => `/api/v1/communities/${start + i + 1}`) as ResourceLink<'communities'>[];

		const json = {
			_links: {
				prev:
					start > 0
						? `/api/v1/communities?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/v1/communities?start=${start}&limit=${limit}`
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
	await page.route('*/**/api/v1/communities/[^/]+', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const id = Number(route.request().url().split('/').pop());

		const json = {
			id,
			name: `itba-${id}`,
			description: `Description ${id}`,
			created_at: new Date().toISOString(),
			meta: `/api/v1/communities/${id}/metadata`,
			images: []
		};

		await route.fulfill({ json });
	});
}

export async function mockCommunityMetadata(page: Page) {
	await page.route('*/**/api/v1/communities/*/metadata', async (route) => {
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
	await page.route('*/**/api/v1/communities/*/threads\\?*', async (route) => {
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
			.map((_, i) => `/api/v1/threads/${start + i + 1}`) as ResourceLink<'threads'>[];

		const json: Paginated<'threads'> = {
			_links: {
				prev:
					start > 0
						? `/api/v1/communities/${name}/threads?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/v1/communities/${name}/threads?start=${start}&limit=${limit}`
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
	await page.route('*/**/api/v1/communities/*/articles\\?*', async (route) => {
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
			.map((_, i) => `/api/v1/articles/${start + i + 1}`) as ResourceLink<'articles'>[];

		const json = {
			_links: {
				prev:
					start > 0
						? `/api/v1/communities/${name}/articles?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/v1/communities/${name}/articles?start=${start}&limit=${limit}`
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
	await page.route('*/**/api/v1/communities/*/subscriptions', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		await route.fulfill({ status: 204 });
	});
}

export async function mockSearchThreads(page: Page) {
	await page.route('*/**/api/v1/search/threads\\?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const json: ResourceLink<'threads'>[] = [
			'/api/v1/threads/1',
			'/api/v1/threads/2',
			'/api/v1/threads/3'
		];

		await route.fulfill({ json });
	});
}

export async function mockSearchUsers(page: Page) {
	await page.route('*/**/api/v1/search/users\\?*', async (route) => {
		if (route.request().method() !== 'GET') {
			throw new Error('Unexpected request method');
		}

		const json: ResourceLink<'users'>[] = [
			'/api/v1/users/user1',
			'/api/v1/users/user2',
			'/api/v1/users/user3'
		];

		await route.fulfill({ json });
	});
}

export async function mockReportList(page: Page) {
	await page.route('*/**/api/v1/reports/*\\?*', async (route) => {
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
			.map((_, i) => `/api/v1/reports/${type}/${start + i + 1}`) as ResourceLink<'reports'>[];

		const json: Paginated<'reports'> = {
			_links: {
				prev:
					start > 0
						? `/api/v1/reports/${type}?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/v1/reports/${type}?start=${start}&limit=${limit}`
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
	await page.route('*/**/api/v1/reports/*/*', async (route) => {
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
			user: '/api/v1/users/user',
			resource: `/api/v1/${type}/1`
		};

		await route.fulfill({ json });
	});
}

export async function mockAdminUserList(page: Page) {
	await page.route('*/**/api/v1/admins/users\\?*', async (route) => {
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
			.map((_, i) => `/api/v1/users/user${start + i + 1}`) as ResourceLink<'users'>[];

		const json: Paginated<'users'> = {
			_links: {
				prev:
					start > 0
						? `/api/v1/admin/users?start=${Math.max(start - limit, 0)}&limit=${limit}`
						: undefined,
				next: `/api/v1/admin/users?start=${start}&limit=${limit}`
			},
			start,
			limit,
			size: results.length,
			results
		};

		await route.fulfill({ json });
	});
}
