import * as API from '../../src/lib/types/api';

/**
 * Mock Report object
 */
export const mockReport: API.Report = {
	id: 1,
	type: 'threads',
	body: 'Inappropriate content',
	status: 'open',
	created_at: '2024-02-04',
	links: {
		self: '/api/reports/1',
		user: '/api/users/1',
		resource: '/api/threads/1'
	}
};

/**
 * Mock User object
 */
export const mockUser: API.User = {
	username: 'testuser',
	language: 'en',
	rank: 1,
	admin: false,
	blocked: false,
	links: {
		self: '/api/users/testuser',
		threads: '/api/threads/testuser',
		image: '/api/images/user-avatar-123',
		pfp: '/api/images/user-avatar-123'
	}
};

/**
 * Mock Tag object
 */
export const mockTag: API.Tag = {
	tag: 'svelte',
	links: {
		self: '/api/tags/svelte',
		threads: '/api/threads?filter=svelte'
	}
};

/**
 * Mock Thread Metadata
 */
export const threadMetadata: API.ThreadMetadata = {
	answers: 43,
	closed: true
};

/**
 * Mock Thread object
 */
export const mockThread: API.Thread = {
	id: 1,
	title: 'Test Thread',
	body: 'Thread content',
	created_at: '2024-01-01',
	links: {
		self: '/api/threads/1',
		user: '/api/users/1',
		community: '/api/communities/1',
		answers: '/api/answers/thread/1',
		meta: '/api/threads/1/metadata',
		images: ['/api/images/article-1-img1', '/api/images/article-1-img2'],
		tags: ['/api/tags/test1']
	}
};

/**
 * Mock Article object
 */
export const mockArticle: API.Article = {
	id: 1,
	title: 'test article',
	body: 'test body for article',
	created_at: '2024-04-02',
	links: {
		self: '/api/articles/1',
		user: '/api/users/user-123',
		community: '/api/communities/1',
		images: ['/api/images/article-1-img1', '/api/images/article-1-img2'],
		tags: ['/api/tags/test1', '/api/tags/test2']
	}
};

/**
 * Mock Community object
 */
export const mockCommunity: API.Community = {
	name: 'test community',
	description: 'testers Haven',
	links: {
		self: '/api/communities/test community',
		admin: '/api/users/user-123',
		image: '/api/images/community-1-img1',
		meta: '/api/communities/test community/metadata',
		threads: '/api/threads/community/test community',
		articles: '/api/articles/community/test community',
		tags: ['/api/tags/testing', '/api/tags/vibetesting'],
		subscriptions: '/api/communities/test community/subscriptions'
	}
};

/**
 * Mock Community Metadata
 */
export const communityMetadata: API.CommunityMetadata = {
	followers: 420,
	threads: 1,
	articles: 1
};

/**
 * Mock Answer object
 */
export const mockAnswer: API.Answer = {
	id: 1,
	body: 'Test answer body',
	created_at: '2023-01-01T00:00:00Z',
	links: {
		self: '/api/answers/1',
		user: '/api/users/user-123',
		parent: '/api/threads/456',
		meta: '/api/answers/1/metadata',
		upvote: '/api/answers/1/upvote',
		answers: '/api/answers/1/answers',
		images: ['/api/images/answer-1-img1', '/api/images/answer-1-img2']
	}
};

/**
 * Mock Answer Metadata
 */
export const mockAnswerMetadata: API.AnswerMetadata = {
	upvotes: 42,
	answers: 3
};
