import { render, fireEvent, screen, waitFor } from '@testing-library/svelte';
import Answer from '../../src/lib/components/Answer.svelte';
import Article from "$lib/components/Article.svelte";
import * as API from '../../src/lib/types/api';
import '@testing-library/jest-dom/vitest';
import { describe, test, beforeEach, expect, vi } from 'vitest';
import * as api from '../../src/lib/modules/api.svelte';
import { goto } from '$app/navigation';
import {tick} from "svelte";

// Mock the API module
vi.mock('../../src/lib/modules/api.svelte', () => ({
    del: vi.fn(),
    exists: vi.fn(),
    put: vi.fn(),
    request: vi.fn()
}));

// Mock the navigation
vi.mock('$app/navigation', () => ({
    goto: vi.fn()
}));


describe('Answer Component', () => {
const mockAnswer: API.Answer = {
  id: 1,
  body: 'Test answer body',
  created_at: '2023-01-01T00:00:00Z',
  meta: '/api/answers/1/metadata',
  user: '/api/users/user-123',
  parent: '/api/threads/456',
  images: [
    '/api/images/answer-1-img1',
    '/api/images/answer-1-img2'
  ]
};

const mockAnswerMetadata: API.AnswerMetadata = {
  upvotes: 42,
  answers: 3
};

const mockUser: API.User = {
  email: 'testuser@example.com',
  language: 'en',
  rank: 1,
  image: '/api/images/user-avatar-123'
};
    beforeEach(() => {
    vi.clearAllMocks();
    
    vi.mocked(api.request).mockImplementation(async (url) => {
        if (url === '/api/answers/1/metadata') {
        return mockAnswerMetadata;
        }
        if (url === '/api/users/user-123') {
        return mockUser;
        }
        throw new Error('Not found');
    });
    });

    test('shows loading state when answer is null', () => {
        vi.mocked(api.request).mockImplementation(() =>
            new Promise(resolve => setTimeout(() => resolve(mockAnswer), 100))
        );

        render(Answer, { props: { answer: null } });

        const skeletonContainer = screen.getByTestId('skeleton-container');
        const skeletonLines = screen.getAllByTestId('skeleton-line');
        expect(skeletonContainer).toBeInTheDocument();
        expect(skeletonLines).toHaveLength(2);
    });

    test('displays answer content when loaded', async () => {
        render(Answer, { props: { answer: mockAnswer } });

        expect(await screen.findByText('Test answer body')).toBeInTheDocument();
        expect(screen.getByText('testuser')).toBeInTheDocument();
        expect(screen.getByText('42')).toBeInTheDocument();
    });

    test('handles upvote interaction', async () => {
        render(Answer, {
            props: {
                answer: mockAnswer,
                correct: false
            }
        });

        const upvoteButton = await screen.findByLabelText('Upvote');
        await fireEvent.click(upvoteButton);

        await waitFor(() => {
            expect(upvoteButton).toHaveAttribute('aria-label', 'Upvote');
        });
    });

    test('shows correct answer indicator when correct=true', async () => {
        render(Answer, {
            props: {
                answer: mockAnswer,
                correct: true
            }
        });

        expect(await screen.findByAltText('Solved')).toBeInTheDocument();
    });

    test('shows mark correct button when owner=true', async () => {
        const mockOnCorrect = vi.fn();
        render(Answer, {
            props: {
                answer: mockAnswer,
                owner: true,
                oncorrect: mockOnCorrect
            }
        });

        const markCorrectButton = await screen.findByTitle('Mark as correct');
        await fireEvent.click(markCorrectButton);

        expect(mockOnCorrect).toHaveBeenCalledWith(mockAnswer.id);
    });

    test('shows options menu when clicked', async () => {
        render(Answer, { props: { answer: mockAnswer } });

        const optionsButton = screen.getByTestId('options-button');
        await fireEvent.click(optionsButton);

        expect(screen.queryByTestId('options-menu')).toBeInTheDocument();
    });

    test('handles user loading states', async () => {
        // Mock the request to resolve after a delay
        vi.mocked(api.request).mockImplementation(() =>
            new Promise(resolve => setTimeout(() => resolve(mockUser), 100))
        );

        render(Answer, { props: { answer: mockAnswer } });

        // Wait a tick to allow the component to render its loading state
        await tick();

        // Assert skeleton is visible before user loads
        expect(screen.getByTestId('user-skeleton')).toBeInTheDocument();

        // Wait for user to load and display name
        expect(await screen.findByText('testuser')).toBeInTheDocument();
    });

    test('handles delete action from options', async () => {

        render(Answer, { props: { answer: mockAnswer } });

        const optionsButton = screen.getByTestId('options-button');
        await fireEvent.click(optionsButton);

        const deleteButton = screen.getByTestId('options-delete');
        await fireEvent.click(deleteButton);

        await waitFor(() => {
            expect(api.del).toHaveBeenCalledWith(`/api/answers/${mockAnswer.id}`);
            expect(goto).toHaveBeenCalled();
        });
    });

    test('renders markdown content correctly', async () => {
        const answerWithMarkdown = {
            ...mockAnswer,
            body: '**Bold text** and [link](https://example.com)',
            images: ['image1.jpg', 'image2.png']
        };

        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        render(Answer, { props: { answer: answerWithMarkdown } });

        // Test bold text rendering
        expect(await screen.findByText('Bold text')).toBeInTheDocument();
        expect(screen.getByText('Bold text')).toHaveStyle('font-weight: bold');

        // Test link rendering
        const link = screen.getByRole('link', { name: 'link' });
        expect(link).toHaveAttribute('href', 'https://example.com');

        // Test images (assuming Markdown component renders them as <img>)
        expect(screen.getAllByRole('img')).toHaveLength(4); // 2 for user, 2 for answer images
    });

    test('displays error toast when upvote fails', async () => {
        vi.spyOn(api, 'put').mockRejectedValue(new Error('API error'));

        render(Answer, {
            props: { answer: mockAnswer }
        });


        const upvoteButton = await screen.findByLabelText('Upvote');
        await fireEvent.click(upvoteButton);

        await waitFor(() => {
            const toast = screen.getByTestId('toast-test');
            expect(toast).toBeInTheDocument();
            expect(toast).toHaveTextContent(/failed to upvote|error/i);
        });
    });

    test('applies correct responsive classes', async () => {
        const { container } = render(Answer, { props: { answer: mockAnswer } });

        const answerDiv = container.querySelector('.answer');
        expect(answerDiv).toHaveClass('grid');
        expect(answerDiv).toHaveClass('gap-4');
        expect(answerDiv).toHaveClass('p-4');
    });
});

describe('Article Component', () => {
    const mockArticle: API.Article = {
        id: 1,
        title: "test article",
        body: "test body for article",
        created_at: "2024-04-02",
        user: '/api/users/user-123',
        community: '/api/communities/com-123',
        images: [
            '/api/images/aritcle-1-img1',
            '/api/images/aritcle-1-img2'
        ],
        tags: ['test1', 'test2']
    };

    const mockCommunity: API.Community = {
        name: "test community",
        description: "testers Haven",
        tags: ['testing', 'vibetesting'],
        meta: '/api/communities/1/metadata',
        image: '/api/images/community-1-img1',
        admin: '/api/users/user-123',
    }

    const communityMetadata: API.CommunityMetadata = {
        followers: 420,
        threads: 1,
        articles: 1
    }

    const mockUser: API.User = {
        email: 'testuser@example.com',
        language: 'en',
        rank: 1,
        image: '/api/images/user-avatar-123'
    };

    beforeEach(() => {
        vi.clearAllMocks();

        vi.mocked(api.request).mockImplementation(async (url) => {
            if (url === '/api/users/user-123') {
                return mockUser;
            } else if (url === '/api/communities/com-123'){
                return mockCommunity;
            } else if (url === '/api/communities/1/metadata'){
                return communityMetadata;
            }
            throw new Error('Not found');
        });
    });

    test('renders article title and basic info', async () => {
        render(Article, { props: { article: mockArticle } });

        expect(await screen.findByText(mockArticle.title)).toBeInTheDocument();
        expect(screen.getByText(mockArticle.body)).toBeInTheDocument();
    });

    test('renders all tags', async () => {
        render(Article, { props: { article: mockArticle } });

        mockArticle.tags.forEach(tag => {
            const tagLink = screen.getByRole('link', { name: '#' + tag });
            expect(tagLink).toBeInTheDocument();
        });
    });

    test('displays user information when loaded', async () => {
        render(Article, { props: { article: mockArticle } });

        expect(await screen.findByText(mockUser.email.split("@")[0])).toBeInTheDocument();
    });

    test('displays community information when loaded', async () => {
        render(Article, { props: { article: mockArticle } });

        expect(await screen.findByRole('link', {name: '@' + mockCommunity.name})).toBeInTheDocument();
    });

    test('in preview mode, renders as a link to full article', async () => {
        render(Article, {
            props: {
                article: mockArticle,
                preview: true
            }
        });

        expect(await screen.findByTestId("preview-test")).toBeInTheDocument();
    });

    test('in preview mode, truncates content', async () => {
        const longArticle = {
            ...mockArticle,
            body: 'This is a very long article body that should be truncated in preview mode.' +
                'This is a very long article body that should be truncated in preview mode.' +
                'This is a very long article body that should be truncated in preview mode.' +
                'This is a very long article body that should be truncated in preview mode.' +
                'This is a very long article body that should be truncated in preview mode.' +
                'This is a very long article body that should be truncated in preview mode.' +
                'This is a very long article body that should be truncated in preview mode.' +
                'This is a very long article body that should be truncated in preview mode.' +
                'This is a very long article body that should be truncated in preview mode.' +
                'This is a very long article body that should be truncated in preview mode.' +
                'This is a very long article body that should be truncated in preview mode.' +
                'This is a very long article body that should be truncated in preview mode.' +
                'This is a very long article body that should be truncated in preview mode.'
        };

        render(Article, {
            props: {
                article: longArticle,
                preview: true
            }
        });

        const displayedText = await screen.findByText(/This is a very long article/);
        expect(displayedText.textContent).not.toBe(longArticle.body);
    });

    test('options menu appears when clicked', async () => {
        render(Article, { props: { article: mockArticle } });

        const optionsButton = screen.getByTestId('options-test');
        await fireEvent.click(optionsButton);

        expect(screen.getByTestId('options-menu')).toBeInTheDocument();
    });

    test('delete option triggers API call', async () => {
        vi.mocked(api.del).mockResolvedValue(undefined);

        render(Article, { props: { article: mockArticle } });

        const optionsButton = screen.getByTestId('options-test');
        await fireEvent.click(optionsButton);

        const deleteButton = screen.getByTestId('options-delete');
        await fireEvent.click(deleteButton);

        await waitFor(() => {
            expect(api.del).toHaveBeenCalledWith(`/api/articles/${mockArticle.id}`);
        });
    });

    test('shows loading state when article is null', async () => {
        render(Article, { props: { article: null } });

        const loaders = screen.getAllByTestId('skeleton-loader');

        expect(loaders.length).toBeGreaterThan(0);
    });

    test('shows error when user fetch fails', async () => {
        vi.mocked(api.request).mockRejectedValueOnce(new Error('Failed to fetch user'));

        render(Article, { props: { article: mockArticle } });

        expect(await screen.findByText(/error/i)).toBeInTheDocument();
    });

    test('renders article images', async () => {
        render(Article, { props: { article: mockArticle } });

        await waitFor(() => {
            mockArticle.images.forEach((_, index) => {
                expect(screen.getByAltText(index.toString())).toBeInTheDocument();
            });
        });
    });
});