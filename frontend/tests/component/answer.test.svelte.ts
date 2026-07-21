import './setup.mock';

import { render, fireEvent, screen, waitFor } from '@testing-library/svelte';
import Answer from '../../src/lib/components/Answer.svelte';
import '@testing-library/jest-dom/vitest';
import { describe, test, expect, vi } from 'vitest';
import type * as API from '../../src/lib/types/api';
import * as api from '../../src/lib/modules/api.svelte';
import { goto } from '$app/navigation';
import { tick } from 'svelte';
import * as PREEXISTING from './utils';

describe('Answer Component', () => {
	test('shows loading state when answer is null', () => {
		vi.mocked(api.request).mockImplementation(
			() => new Promise((resolve) => setTimeout(() => resolve(PREEXISTING.mockAnswer), 100))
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
		// In the component, the UserBox is rendered with the user data fetched via answer.links.user
		expect(screen.getByText(PREEXISTING.mockUser.username)).toBeInTheDocument();
		expect(screen.getByText(PREEXISTING.mockAnswerMetadata.upvotes)).toBeInTheDocument();
	});

	test('handles upvote interaction', async () => {
		vi.mocked(api.put).mockResolvedValue(null);
		// Ensure exists returns false so the component shows the "Upvote" state
		vi.mocked(api.exists).mockResolvedValue(false);

		render(Answer, {
			props: {
				answer: PREEXISTING.mockAnswer,
				correct: false
			}
		});

		await tick();

		const upvoteButton = screen.getByTestId('upvote-test');
		await fireEvent.click(upvoteButton);

		await waitFor(() => {
			// Updated to use the new link structure
			expect(api.put).toHaveBeenCalledWith(PREEXISTING.mockAnswer.links.upvote);
		});
	});

	test('handles del vote interaction', async () => {
		vi.mocked(api.del).mockResolvedValue(undefined);
		// Ensure exists returns true so the component shows the "Remove upvote" state
		vi.mocked(api.exists).mockResolvedValue(true);

		render(Answer, {
			props: {
				answer: PREEXISTING.mockAnswer,
				correct: false
			}
		});

		await tick();

		const upvoteButton = screen.getByTestId('upvote-test');
		await fireEvent.click(upvoteButton);

		await waitFor(() => {
			// Updated to use the new link structure
			expect(api.del).toHaveBeenCalledWith(PREEXISTING.mockAnswer.links.upvote);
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

		// Component passes the whole answer object back
		expect(mockOnCorrect).toHaveBeenCalledWith(PREEXISTING.mockAnswer);
	});

	test('shows options menu when clicked', async () => {
		render(Answer, { props: { answer: PREEXISTING.mockAnswer } });

		const optionsButton = screen.getByTestId('options-button');
		await fireEvent.click(optionsButton);

		expect(screen.queryByTestId('options-menu')).toBeInTheDocument();
	});

	test('handles user loading states', async () => {
		vi.mocked(api.request).mockImplementation(
			(link) => {
				if (link === PREEXISTING.mockAnswer.links.user) {
					return new Promise((resolve) => setTimeout(() => resolve(PREEXISTING.mockUser), 100));
				}
				return Promise.resolve({});
			}
		);

		render(Answer, { props: { answer: PREEXISTING.mockAnswer } });

		await tick();

		// UserBox renders a skeleton while loading
		expect(screen.getByTestId('user-skeleton')).toBeInTheDocument();

		expect(await screen.findByText(PREEXISTING.mockUser.username)).toBeInTheDocument();
	});

	test('handles delete action from options', async () => {
		vi.mocked(api.del).mockResolvedValue(undefined);
		
		render(Answer, { props: { answer: PREEXISTING.mockAnswer } });

		const optionsButton = screen.getByTestId('options-button');
		await fireEvent.click(optionsButton);

		const deleteButton = screen.getByTestId('options-delete');
		await fireEvent.click(deleteButton);

		await waitFor(() => {
			// Updated to use answer.links.self
			expect(api.del).toHaveBeenCalledWith(PREEXISTING.mockAnswer.links.self);
			expect(goto).toHaveBeenCalled();
		});
	});

	test('renders markdown content correctly', async () => {
		const answerWithMarkdown: API.Answer = {
			...PREEXISTING.mockAnswer,
			body: '**Bold text**',
			links: {
				...PREEXISTING.mockAnswer.links,
				images: ['/api/images/1', '/api/images/2']
			}
		};

		render(Answer, { props: { answer: answerWithMarkdown } });

		expect(await screen.findByText('Bold text')).toBeInTheDocument();
		
		// Markdown component receives the body and formatted images
		// It renders images with alt tags [0], [1], etc.
		expect(screen.getByAltText('0')).toHaveAttribute('src', '/api/images/1');
		expect(screen.getByAltText('1')).toHaveAttribute('src', '/api/images/2');
	});
});