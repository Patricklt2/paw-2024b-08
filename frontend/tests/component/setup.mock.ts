import { beforeEach, vi } from 'vitest';
import * as api from '$lib/modules/api.svelte.js';
import * as PREEXISTING from './utils';

if (typeof Element !== 'undefined' && !Element.prototype.animate) {
    Element.prototype.animate = vi.fn().mockReturnValue({
        finished: Promise.resolve(),
        cancel: vi.fn(),
        pause: vi.fn(),
        play: vi.fn(),
        reverse: vi.fn(),
        finish: vi.fn(),
        currentTime: 0,
        startTime: 0,
        onfinish: null,
        oncancel: null,
    });
}

vi.mock('$lib/modules/api.svelte', () => ({
	del: vi.fn(),
	exists: vi.fn(),
	put: vi.fn(),
	patch: vi.fn(),
	send: {
		auth: vi.fn()
	},
	upload: vi.fn(),
	auth: vi.fn(),
	request: vi.fn(),
	ApiError: class MockApiError extends Error {
		constructor(public status: number, message?: string) {
			super(message);
			this.name = 'ApiError';
		}
	}
}));

vi.mock('$app/navigation', () => ({
	goto: vi.fn()
}));

const pattern = /\/api\/(threads|answers|articles|reports|users|communities)\/[^/]+$/;

beforeEach(() => {
	vi.clearAllMocks();

	vi.mocked(api.request).mockImplementation(async (url) => {
		if (!url) return new Promise(() => {});

		const urlString = url.toString();

		if (urlString === PREEXISTING.mockAnswer.links.meta) return PREEXISTING.mockAnswerMetadata;
		if (urlString === PREEXISTING.mockAnswer.links.user) return PREEXISTING.mockUser;
		if (urlString === PREEXISTING.mockAnswer.links.upvote) return {};
		
		if (urlString === PREEXISTING.mockThread.links.meta) return PREEXISTING.threadMetadata;
		if (urlString === PREEXISTING.mockThread.links.user) return PREEXISTING.mockUser;
		if (urlString === PREEXISTING.mockThread.links.answers) return { results: [PREEXISTING.mockAnswer] };

		if (urlString === PREEXISTING.mockArticle.links.user) return PREEXISTING.mockUser;
		if (urlString === PREEXISTING.mockArticle.links.community) return PREEXISTING.mockCommunity;
		
		if (urlString === PREEXISTING.mockCommunity.links.meta) return PREEXISTING.communityMetadata;
		if (urlString === PREEXISTING.mockCommunity.links.admin) return PREEXISTING.mockUser;
		
		if (urlString === PREEXISTING.mockReport.links.user) return PREEXISTING.mockUser;
		if (urlString === PREEXISTING.mockReport.links.resource) {
			if (PREEXISTING.mockReport.type === 'threads') return PREEXISTING.mockThread;
			if (PREEXISTING.mockReport.type === 'articles') return PREEXISTING.mockArticle;
			if (PREEXISTING.mockReport.type === 'answers') return PREEXISTING.mockAnswer;
		}

		if (urlString.includes('/api/tags/')) {
			const name = decodeURIComponent(urlString.split('/').pop() ?? '');
			return { tag: name, links: { self: urlString, threads: `/api/threads?filter=${name}` } };
		}

		if (pattern.test(urlString)) {
			if (urlString.includes('/api/threads/')) return PREEXISTING.mockThread;
			if (urlString.includes('/api/answers/')) return PREEXISTING.mockAnswer;
			if (urlString.includes('/api/articles/')) return PREEXISTING.mockArticle;
			if (urlString.includes('/api/reports/')) return PREEXISTING.mockReport;
			if (urlString.includes('/api/users/')) return PREEXISTING.mockUser;
			if (urlString.includes('/api/communities/')) return PREEXISTING.mockCommunity;
		}

		if (urlString.includes('?start=')) {
			if (urlString.includes('/api/threads')) {
				return {
					results: [PREEXISTING.mockThread],
					_links: { next: '/api/threads?start=1&limit=1' }
				};
			}
		}

		throw new Error(`No mock implementation for URL: ${urlString}`);
	});
});