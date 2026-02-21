import type { Page } from '@playwright/test';

import type {
    Answer,
    Article,
    Community,
    Report,
    Thread,
    ThreadMetadata,
    User
} from '../src/lib/types/api';

export async function mockImages(page: Page) {
    await page.route('*/**/api/images/*', async (route) => {
        if (route.request().method() !== 'GET') {
            throw new Error('Unexpected request method');
        }

        await route.fulfill({
            path: `../static/cached/favicon.png?v=1`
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
            .map((_, i) => `/api/users/user${i + 1}`);

        await route.fulfill({ json: results });
    });
}

export async function mockUsers(page: Page) {
    await page.route('*/**/api/users/*', async (route) => {
        if (route.request().method() !== 'GET') {
            throw new Error('Unexpected request method');
        }

        const username = route.request().url().split('/').pop() || 'user';

        const json: User = {
            username,
            language: 'es',
            rank: 1,
            admin: false,
            blocked: false,
            links: {
                self: `/api/users/${username}`,
                threads: `/api/users/threads?user=${username}`,
                image: '/api/images/1'
            }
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

        if (start < 0) throw new Error('Invalid start parameter');
        if (Number.isNaN(limit) || limit < 1) throw new Error('Invalid limit parameter');

        const results = new Array(limit)
            .fill(null)
            .map((_, i) => `/api/threads/${start + i + 1}`);

        const links = [];
        if (start > 0) {
            links.push(`<${url.origin}${url.pathname}?start=${Math.max(start - limit, 0)}&limit=${limit}>; rel="prev"`);
        }
        links.push(`<${url.origin}${url.pathname}?start=${start + limit}&limit=${limit}>; rel="next"`);

        await route.fulfill({
            json: results,
            headers: { Link: links.join(', ') }
        });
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
            tags: [],
            links: {
                self: `/api/threads/${id}`,
                meta: `/api/threads/${id}/metadata`,
                user: '/api/users/user',
                answers: `/api/threads?thread=${id}`,
                correct: '/api/answers/1',
                images: []
            }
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

        if (start < 0) throw new Error('Invalid start parameter');
        if (Number.isNaN(limit) || limit < 1) throw new Error('Invalid limit parameter');

        const results = new Array(limit)
            .fill(null)
            .map((_, i) => `/api/answers/${start + i + 1}`);

        const links = [];
        if (start > 0) {
            links.push(`<${url.origin}${url.pathname}?start=${Math.max(start - limit, 0)}&limit=${limit}>; rel="prev"`);
        }
        links.push(`<${url.origin}${url.pathname}?start=${start + limit}&limit=${limit}>; rel="next"`);

        await route.fulfill({
            json: results,
            headers: { Link: links.join(', ') }
        });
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
            links: {
                self: `/api/answers/${id}`,
                meta: `/api/answers/${id}/metadata`,
                user: '/api/users/user',
                parent: '/api/threads/1',
                upvote: `/api/answers/${id}/upvote`,
                answers: `/api/answers/${id}/answers`,
                images: []
            }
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
            upvotes: 0,
            answers: 0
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

        if (start < 0) throw new Error('Invalid start parameter');
        if (Number.isNaN(limit) || limit < 1) throw new Error('Invalid limit parameter');

        const results = new Array(limit)
            .fill(null)
            .map((_, i) => `/api/answers/${start + i + 1}`);

        const links = [];
        if (start > 0) {
            links.push(`<${url.origin}${url.pathname}?start=${Math.max(start - limit, 0)}&limit=${limit}>; rel="prev"`);
        }
        links.push(`<${url.origin}${url.pathname}?start=${start + limit}&limit=${limit}>; rel="next"`);

        await route.fulfill({
            json: results,
            headers: { Link: links.join(', ') }
        });
    });
}

export async function mockArticles(page: Page) {
    await page.route('*/**/api/articles/[^/]+', async (route) => {
        if (route.request().method() !== 'GET') {
            throw new Error('Unexpected request method');
        }

        const id = Number(route.request().url().split('/').pop());

        const json: Article = {
            id,
            title: `Article ${id}`,
            body: `Body ${id}`,
            created_at: new Date().toISOString(),
            tags: [],
            links: {
                self: `/api/articles/${id}`,
                user: '/api/users/user',
                community: '/api/communities/itba',
                images: []
            }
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

        if (start < 0) throw new Error('Invalid start parameter');
        if (Number.isNaN(limit) || limit < 1) throw new Error('Invalid limit parameter');

        const results = new Array(limit)
            .fill(null)
            .map((_, i) => `/api/communities/${start + i + 1}`);

        const links = [];
        if (start > 0) {
            links.push(`<${url.origin}${url.pathname}?start=${Math.max(start - limit, 0)}&limit=${limit}>; rel="prev"`);
        }
        links.push(`<${url.origin}${url.pathname}?start=${start + limit}&limit=${limit}>; rel="next"`);

        await route.fulfill({
            json: results,
            headers: { Link: links.join(', ') }
        });
    });
}

export async function mockCommunities(page: Page) {
    await page.route('*/**/api/communities/[^/]+', async (route) => {
        if (route.request().method() !== 'GET') {
            throw new Error('Unexpected request method');
        }

        const name = route.request().url().split('/').pop() || 'community';

        const json: Community = {
            name,
            description: `Description ${name}`,
            tags: [],
            links: {
                self: `/api/communities/${name}`,
                meta: `/api/communities/${name}/metadata`,
                admin: '/api/users/admin',
                image: '/api/images/1',
                threads: `/api/threads?community=${name}`,
                articles: `/api/articles?community=${name}`,
                subscriptions: `/api/communities/${name}/subscriptions`
            }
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
            followers: 10,
            threads: 10,
            articles: 10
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

        if (start < 0) throw new Error('Invalid start parameter');
        if (Number.isNaN(limit) || limit < 1) throw new Error('Invalid limit parameter');

        const nameMatch = route.request().url().match(/\/communities\/([^/]+)\//);
        const name = nameMatch ? nameMatch[1] : 'unknown';

        const results = new Array(limit)
            .fill(null)
            .map((_, i) => `/api/threads/${start + i + 1}`);

        const links = [];
        if (start > 0) {
            links.push(`<${url.origin}${url.pathname}?start=${Math.max(start - limit, 0)}&limit=${limit}>; rel="prev"`);
        }
        links.push(`<${url.origin}${url.pathname}?start=${start + limit}&limit=${limit}>; rel="next"`);

        await route.fulfill({
            json: results,
            headers: { Link: links.join(', ') }
        });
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

        if (start < 0) throw new Error('Invalid start parameter');
        if (Number.isNaN(limit) || limit < 1) throw new Error('Invalid limit parameter');

        const nameMatch = route.request().url().match(/\/communities\/([^/]+)\//);
        const name = nameMatch ? nameMatch[1] : 'unknown';

        const results = new Array(limit)
            .fill(null)
            .map((_, i) => `/api/articles/${start + i + 1}`);

        const links = [];
        if (start > 0) {
            links.push(`<${url.origin}${url.pathname}?start=${Math.max(start - limit, 0)}&limit=${limit}>; rel="prev"`);
        }
        links.push(`<${url.origin}${url.pathname}?start=${start + limit}&limit=${limit}>; rel="next"`);

        await route.fulfill({
            json: results,
            headers: { Link: links.join(', ') }
        });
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

        const json = ['/api/threads/1', '/api/threads/2', '/api/threads/3'];

        await route.fulfill({ json });
    });
}

/**
 * @deprecated The search feature was merged into the /users endpoint.
 */
export async function mockSearchUsers(page: Page) {
    await page.route('*/**/api/search/users\\?*', async (route) => {
        if (route.request().method() !== 'GET') {
            throw new Error('Unexpected request method');
        }

        const json = [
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

        if (start < 0) throw new Error('Invalid start parameter');
        if (Number.isNaN(limit) || limit < 1) throw new Error('Invalid limit parameter');

        const typeMatch = url.pathname.match(/\/reports\/([^/]+)\?/);
        const type = typeMatch ? typeMatch[1] : 'unknown';

        const results = new Array(limit)
            .fill(null)
            .map((_, i) => `/api/reports/${type}/${start + i + 1}`);

        const links = [];
        if (start > 0) {
            links.push(`<${url.origin}${url.pathname}?start=${Math.max(start - limit, 0)}&limit=${limit}>; rel="prev"`);
        }
        links.push(`<${url.origin}${url.pathname}?start=${start + limit}&limit=${limit}>; rel="next"`);

        await route.fulfill({
            json: results,
            headers: { Link: links.join(', ') }
        });
    });
}

export async function mockReports(page: Page) {
    await page.route('*/**/api/reports/*/*', async (route) => {
        if (route.request().method() !== 'GET') {
            throw new Error('Unexpected request method');
        }

        const params = route.request().url().split('/');
        const id = Number(params.pop());
        const type = params.pop() as 'threads' | 'answers' | 'articles';

        const json: Report = {
            id,
            type,
            body: `Reason ${id}`,
            status: 'open',
            created_at: new Date().toISOString(),
            links: {
                self: `/api/reports/${type}/${id}`,
                resource: `/api/${type}/1`,
                user: '/api/users/user'
            }
        };

        await route.fulfill({ json });
    });
}

export async function mockAdminUserList(page: Page) {
    await page.route('*/**/api/users\\?*', async (route) => {
        if (route.request().method() !== 'GET') {
            throw new Error('Unexpected request method');
        }

        const url = new URL(route.request().url());
        const start = Number(url.searchParams.get('start')) || 0;
        const limit = Number(url.searchParams.get('limit'));

        if (start < 0) throw new Error('Invalid start parameter');
        if (Number.isNaN(limit) || limit < 1) throw new Error('Invalid limit parameter');

        const results = new Array(limit)
            .fill(null)
            .map((_, i) => `/api/users/user${start + i + 1}`);

        const links = [];
        if (start > 0) {
            links.push(`<${url.origin}${url.pathname}?start=${Math.max(start - limit, 0)}&limit=${limit}>; rel="prev"`);
        }
        links.push(`<${url.origin}${url.pathname}?start=${start + limit}&limit=${limit}>; rel="next"`);

        await route.fulfill({
            json: results,
            headers: { Link: links.join(', ') }
        });
    });
}