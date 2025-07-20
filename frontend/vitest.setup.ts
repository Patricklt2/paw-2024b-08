// vitest.setup.ts
import {beforeEach, vi} from 'vitest';
import * as api from "./src/lib/modules/api.svelte";
import * as PREEXISTING from "./tests/component/utils";

// Basic global mocks (minimal implementations)
vi.mock('$lib/modules/api.svelte', () => ({
    del: vi.fn(),
    exists: vi.fn(),
    put: vi.fn(),
    request: vi.fn() // No implementation here
}));

vi.mock('$app/navigation', () => ({
    goto: vi.fn()
}));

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
        }
        // Report mock cases
        else if (url === PREEXISTING.mockReport.user) {
            return PREEXISTING.mockUser;
        } else if (url === PREEXISTING.mockReport.resource) {
            return PREEXISTING.mockThread;
        }
        // Default case
        else {
            throw new Error(`No mock implementation for URL: ${url}`);
        }
    });
});