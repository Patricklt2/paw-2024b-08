import { render, fireEvent, screen, waitFor } from '@testing-library/svelte';
import Answer from '../../src/lib/components/Answer.svelte';
import Article from "$lib/components/Article.svelte";
import '@testing-library/jest-dom/vitest';
import { describe, test, expect, vi } from 'vitest';
import * as api from '../../src/lib/modules/api.svelte';
import { goto } from '$app/navigation';
import {tick} from "svelte";
import BlockedContent from "$lib/components/BlockedContent.svelte";
import Toast from "$lib/components/Toast.svelte";
import * as PREEXISTING from './utils';

describe('Answer Component', () => {
    test('shows loading state when answer is null', () => {
        vi.mocked(api.request).mockImplementation(() =>
            new Promise(resolve => setTimeout(() => resolve(PREEXISTING.mockAnswer), 100))
        );

        render(Answer, { props: { answer: null } });

        const skeletonContainer = screen.getByTestId('skeleton-container');
        const skeletonLines = screen.getAllByTestId('skeleton-line');
        expect(skeletonContainer).toBeInTheDocument();
        expect(skeletonLines).toHaveLength(2);
    });

    test('displays answer content when loaded', async () => {
        render(Answer, { props: { answer: PREEXISTING.mockAnswer } });

        expect(await screen.findByText(PREEXISTING.mockAnswer.body)).toBeInTheDocument();
        expect(screen.getByText(PREEXISTING.mockUser.email.split('@')[0])).toBeInTheDocument();
        expect(screen.getByText(PREEXISTING.mockAnswerMetadata.upvotes)).toBeInTheDocument();
    });

    test('handles upvote interaction', async () => {
        render(Answer, {
            props: {
                answer: PREEXISTING.mockAnswer,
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
                answer: PREEXISTING.mockAnswer,
                correct: true
            }
        });

        expect(await screen.findByAltText('Solved')).toBeInTheDocument();
    });

    test('shows mark correct button when owner=true', async () => {
        const mockOnCorrect = vi.fn();
        render(Answer, {
            props: {
                answer: PREEXISTING.mockAnswer,
                owner: true,
                oncorrect: mockOnCorrect
            }
        });

        const markCorrectButton = await screen.findByTitle('Mark as correct');
        await fireEvent.click(markCorrectButton);

        expect(mockOnCorrect).toHaveBeenCalledWith(PREEXISTING.mockAnswer.id);
    });

    test('shows options menu when clicked', async () => {
        render(Answer, { props: { answer: PREEXISTING.mockAnswer } });

        const optionsButton = screen.getByTestId('options-button');
        await fireEvent.click(optionsButton);

        expect(screen.queryByTestId('options-menu')).toBeInTheDocument();
    });

    test('handles user loading states', async () => {
        // Mock the request to resolve after a delay
        vi.mocked(api.request).mockImplementation(() =>
            new Promise(resolve => setTimeout(() => resolve(PREEXISTING.mockUser), 100))
        );

        render(Answer, { props: { answer: PREEXISTING.mockAnswer } });

        // Wait a tick to allow the component to render its loading state
        await tick();

        // Assert skeleton is visible before user loads
        expect(screen.getByTestId('user-skeleton')).toBeInTheDocument();

        // Wait for user to load and display name
        expect(await screen.findByText('testuser')).toBeInTheDocument();
    });

    test('handles delete action from options', async () => {

        render(Answer, { props: { answer: PREEXISTING.mockAnswer } });

        const optionsButton = screen.getByTestId('options-button');
        await fireEvent.click(optionsButton);

        const deleteButton = screen.getByTestId('options-delete');
        await fireEvent.click(deleteButton);

        await waitFor(() => {
            expect(api.del).toHaveBeenCalledWith(`/api/answers/${PREEXISTING.mockAnswer.id}`);
            expect(goto).toHaveBeenCalled();
        });
    });

    test('renders markdown content correctly', async () => {
        const answerWithMarkdown = {
            ...PREEXISTING.mockAnswer,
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
            props: { answer: PREEXISTING.mockAnswer }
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
        const { container } = render(Answer, { props: { answer: PREEXISTING.mockAnswer } });

        const answerDiv = container.querySelector('.answer');
        expect(answerDiv).toHaveClass('grid');
        expect(answerDiv).toHaveClass('gap-4');
        expect(answerDiv).toHaveClass('p-4');
    });
});

describe('Article Component', () => {
    test('renders article title and basic info', async () => {
        render(Article, { props: { article: PREEXISTING.mockArticle } });

        expect(await screen.findByText(PREEXISTING.mockArticle.title)).toBeInTheDocument();
        expect(screen.getByText(PREEXISTING.mockArticle.body)).toBeInTheDocument();
    });

    test('renders all tags', async () => {
        render(Article, { props: { article: PREEXISTING.mockArticle } });

        PREEXISTING.mockArticle.tags.forEach(tag => {
            const tagLink = screen.getByRole('link', { name: '#' + tag });
            expect(tagLink).toBeInTheDocument();
        });
    });

    test('displays user information when loaded', async () => {
        render(Article, { props: { article: PREEXISTING.mockArticle } });

        expect(await screen.findByText(PREEXISTING.mockUser.email.split("@")[0])).toBeInTheDocument();
    });

    test('displays community information when loaded', async () => {
        render(Article, { props: { article: PREEXISTING.mockArticle } });

        expect(await screen.findByRole('link', {name: '@' + PREEXISTING.mockCommunity.name})).toBeInTheDocument();
    });

    test('in preview mode, renders as a link to full article', async () => {
        render(Article, {
            props: {
                article: PREEXISTING.mockArticle,
                preview: true
            }
        });

        expect(await screen.findByTestId("preview-test")).toBeInTheDocument();
    });

    test('in preview mode, truncates content', async () => {
        const longArticle = {
            ...PREEXISTING.mockArticle,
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
        render(Article, { props: { article: PREEXISTING.mockArticle } });

        const optionsButton = screen.getByTestId('options-test');
        await fireEvent.click(optionsButton);

        expect(screen.getByTestId('options-menu')).toBeInTheDocument();
    });

    test('delete option triggers API call', async () => {
        vi.mocked(api.del).mockResolvedValue(undefined);

        render(Article, { props: { article: PREEXISTING.mockArticle } });

        const optionsButton = screen.getByTestId('options-test');
        await fireEvent.click(optionsButton);

        const deleteButton = screen.getByTestId('options-delete');
        await fireEvent.click(deleteButton);

        await waitFor(() => {
            expect(api.del).toHaveBeenCalledWith(`/api/articles/${PREEXISTING.mockArticle.id}`);
        });
    });

    test('shows loading state when article is null', async () => {
        render(Article, { props: { article: null } });

        const loaders = screen.getAllByTestId('skeleton-loader');

        expect(loaders.length).toBeGreaterThan(0);
    });

    test('shows error when user fetch fails', async () => {
        vi.mocked(api.request).mockRejectedValueOnce(new Error('Failed to fetch user'));

        render(Article, { props: { article: PREEXISTING.mockArticle } });

        expect(await screen.findByText(/error/i)).toBeInTheDocument();
    });

    test('renders article images', async () => {
        render(Article, { props: { article: PREEXISTING.mockArticle } });

        await waitFor(() => {
            PREEXISTING.mockArticle.images.forEach((_, index) => {
                expect(screen.getByAltText(index.toString())).toBeInTheDocument();
            });
        });
    });
});

describe('BlockedContent Component', () => {
    test('shows loading state when report is null', () => {
        render(BlockedContent, { props: { report: null } });
        expect(screen.getByText(/loading/i)).toBeInTheDocument();
    });

    test('displays report details when loaded', async () => {
        render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

        // Wait for content to load
        await waitFor(() => {
            expect(screen.getByText(PREEXISTING.mockReport.body)).toBeInTheDocument();
            expect(screen.getByText(PREEXISTING.mockUser.email.split('@')[0])).toBeInTheDocument();
            expect(screen.getByText(PREEXISTING.mockThread.title)).toBeInTheDocument();
        });
    });

    test('handles thread reports correctly', async () => {
        render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

        await waitFor(() => {
            const link = screen.getByRole('link', { name: /report title/i });
            expect(link).toHaveAttribute('href', `/thread/${PREEXISTING.mockThread.id}`);
        });
    });

    test('handles answer reports correctly', async () => {
        const answerReport = {
            ...PREEXISTING.mockReport,
            type: 'answers',
            resource: '/api/answers/1'
        };

        vi.mocked(api.request).mockImplementation(async (url) => {
            if (url === answerReport.user) return PREEXISTING.mockUser;
            if (url === answerReport.resource) return PREEXISTING.mockAnswer;
            throw new Error('Not found');
        });

        render(BlockedContent, { props: { report: answerReport } });

        await waitFor(() => {
            const link = screen.getByRole('link', { name: /report answer/i });
            expect(link).toHaveAttribute('href', `/answer/${PREEXISTING.mockAnswer.id}`);
            expect(screen.getByText(PREEXISTING.mockAnswer.body)).toBeInTheDocument();
        });
    });

    test('handles article reports correctly', async () => {
        const articleReport = {
            ...PREEXISTING.mockReport,
            type: 'articles',
            resource: '/api/articles/1'
        };


        vi.mocked(api.request).mockImplementation(async (url) => {
            if (url === articleReport.user) return PREEXISTING.mockUser;
            if (url === articleReport.resource) return PREEXISTING.mockArticle;
            throw new Error('Not found');
        });

        render(BlockedContent, { props: { report: articleReport } });

        await waitFor(() => {
            const link = screen.getByRole('link', { name: /report title/i });
            expect(link).toHaveAttribute('href', `/article/${PREEXISTING.mockArticle.id}`);
            expect(screen.getByText(PREEXISTING.mockArticle.title)).toBeInTheDocument();
        });
    });

    test('handles unblock action successfully', async () => {
        vi.mocked(api.patch).mockResolvedValue({});

        render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

        // Wait for content to load
        await screen.findByText(PREEXISTING.mockThread.title);

        const unblockButton = screen.getByRole('button', { name: /unblock/i });
        await fireEvent.click(unblockButton);

        await waitFor(() => {
            expect(api.patch).toHaveBeenCalledWith(
                `/api/reports/${PREEXISTING.mockReport.type}/${PREEXISTING.mockReport.id}`,
                expect.any(FormData)
            );
        });
    });

    test('shows error when unblock fails', async () => {
        vi.mocked(api.patch).mockRejectedValue(new Error('Api error'));

        render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

        await screen.findByText(PREEXISTING.mockThread.title);
        const unblockButton = screen.getByRole('button', { name: /unblock/i });
        await fireEvent.click(unblockButton);

        // Verify Toast is shown (since Toast is mocked, we can check if it was called)
        await waitFor(() => {
            expect(Toast).toHaveBeenCalled();
        });
    });

    test('shows error when data loading fails', async () => {
        vi.mocked(api.request).mockRejectedValue(new Error('Failed to load'));

        render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

        await waitFor(() => {
            expect(Toast).toHaveBeenCalled();
        });
    });
});