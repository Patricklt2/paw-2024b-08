// vitest.setup.ts
import {beforeEach, vi} from 'vitest';
import * as api from "./src/lib/modules/api.svelte";
import * as PREEXISTING from "./tests/component/utils";

// Basic global mocks (minimal implementations)
vi.mock('$lib/modules/api.svelte', () => ({
    del: vi.fn(),
    exists: vi.fn(),
    put: vi.fn(),
    patch: vi.fn(),
    send: {
        auth: vi.fn()
    },
    auth: vi.fn(),
    request: vi.fn(), // No implementation here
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

const pattern =  /\/api\/(threads|answers|articles)\/\d+/;

beforeEach(() => {
    vi.clearAllMocks();

    vi.mocked(api.request).mockImplementation(async (url) => {
        // Answer mock cases
        if (url === PREEXISTING.mockAnswer.meta) {
            return PREEXISTING.mockAnswerMetadata;
        } else if (url === PREEXISTING.mockAnswer.user) {
            return PREEXISTING.mockUser;
        }
        // Article mock cases
        else if (url === PREEXISTING.mockArticle.user) {
            return PREEXISTING.mockUser;
        } else if (url === PREEXISTING.mockArticle.community) {
            return PREEXISTING.mockCommunity;
        } else if (url === PREEXISTING.mockCommunity.meta) {
            return PREEXISTING.communityMetadata;
        } else if (url === PREEXISTING.mockThread.meta){
            return PREEXISTING.threadMetadata;
        }
        // Report mock cases
        else if (url === PREEXISTING.mockReport.user) {
            return PREEXISTING.mockUser;
        } else if (pattern.test(url)) {
            if(url.includes('threads')) {
                return PREEXISTING.mockThread;
            } else if( url.includes('answers')){
                return PREEXISTING.mockAnswer;
            } else if( url.includes('articles')){
                return PREEXISTING.mockArticle;
            }
        }
        // Default case
        else if (url === '/api/threads?start=0&limit=2') {
                return {
                    results: [
                        {id: 1, title: 'Test Thread'},
                        {id: 2, title: 'Second Thread'}
                    ],
                    _links: {
                        self: '/api/threads?start=0&limit=2',
                        next: '/api/threads?start=2&limit=2'
                    }
                };
        } else if (url === '/api/threads?start=2&limit=2') {
            return {
                results: [
                    {id: 3, title: 'Third Thread'}
                ],
                _links: {
                    self: '/api/threads?start=2&limit=2',
                    next: null
                }
            };
        } else {
            throw new Error(`No mock implementation for URL: ${url}`);
        }
    });
});