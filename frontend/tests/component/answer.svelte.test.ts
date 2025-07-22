import { render, fireEvent, screen, waitFor } from '@testing-library/svelte';
import Answer from '../../src/lib/components/Answer.svelte';
import '@testing-library/jest-dom/vitest';
import { describe, test, expect, vi } from 'vitest';
import * as api from '../../src/lib/modules/api.svelte';
import { goto } from '$app/navigation';
import {tick} from "svelte";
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
        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        vi.mocked(api.put).mockResolvedValue({});

        render(Answer, {
            props: {
                answer: PREEXISTING.mockAnswer,
                correct: false
            }
        });

        await tick();

        const upvoteButton = screen.getByTestId("upvote-test");
        await fireEvent.click(upvoteButton);

        await waitFor(() => {
            expect(api.put).toHaveBeenCalledWith(
                `/api/answers/${PREEXISTING.mockAnswer.id}/upvote`
            );
        });
    });

    test('handles del vote interaction', async () => {
        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        vi.mocked(api.del).mockResolvedValue({});
        vi.mocked(api.exists).mockResolvedValue(true);

        render(Answer, {
            props: {
                answer: PREEXISTING.mockAnswer,
                correct: false
            }
        });

        await tick();

        const upvoteButton = screen.getByTestId("upvote-test");
        await fireEvent.click(upvoteButton);

        await waitFor(() => {
            expect(api.del).toHaveBeenCalledWith(
                `/api/answers/${PREEXISTING.mockAnswer.id}/upvote`
            );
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

    test('applies correct responsive classes', async () => {
        const { container } = render(Answer, { props: { answer: PREEXISTING.mockAnswer } });

        const answerDiv = container.querySelector('.answer');
        expect(answerDiv).toHaveClass('grid');
        expect(answerDiv).toHaveClass('gap-4');
        expect(answerDiv).toHaveClass('p-4');
    });
});