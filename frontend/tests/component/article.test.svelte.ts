import './setup.mock';

import { describe, expect, test, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/svelte';
import Article from '$lib/components/Article.svelte';
import '@testing-library/jest-dom/vitest';
import * as PREEXISTING from './utils';
import * as api from '$lib/modules/api.svelte';

describe('Article Component', () => {
	test('renders article title and basic info', async () => {
		render(Article, { props: { article: PREEXISTING.mockArticle } });

		expect(await screen.findByText(PREEXISTING.mockArticle.title)).toBeInTheDocument();
		expect(screen.getByText(PREEXISTING.mockArticle.body)).toBeInTheDocument();
	});

	test('renders all tags', async () => {
		render(Article, { props: { article: PREEXISTING.mockArticle } });

		const loaders = screen.getAllByTestId('tag');
		expect(loaders.length).toBeGreaterThan(0);
	});

	test('displays user information when loaded', async () => {
		render(Article, { props: { article: PREEXISTING.mockArticle } });

		expect(await screen.findByText(PREEXISTING.mockUser.username)).toBeInTheDocument();
	});

	test('displays community information when loaded', async () => {
		render(Article, { props: { article: PREEXISTING.mockArticle } });

		expect(
			await screen.findByText("c/" + PREEXISTING.mockCommunity.name)
		).toBeInTheDocument();
	});

	test('in preview mode, renders as a link to full article', async () => {
		render(Article, {
			props: {
				article: PREEXISTING.mockArticle,
				preview: true
			}
		});

		expect(await screen.findByTestId('preview-test')).toBeInTheDocument();
	});

	test('in preview mode, truncates content', async () => {
		const longArticle = {
			...PREEXISTING.mockArticle,
			body:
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
		// Reject only the user request; tags/community keep the default mock
		const base = vi.mocked(api.request).getMockImplementation()!;
		vi.mocked(api.request).mockImplementation(async (url, content, options, f) => {
			if (url === PREEXISTING.mockArticle.links.user) {
				throw new Error('Failed to fetch user');
			}
			return base(url, content, options, f);
		});

		render(Article, { props: { article: PREEXISTING.mockArticle } });

		expect(await screen.findByText(/error/i)).toBeInTheDocument();
	});

	test('renders article images via markdown', async () => {
		render(Article, { props: { article: PREEXISTING.mockArticle } });

		await waitFor(() => {
			PREEXISTING.mockArticle.links.images.forEach((url, index) => {
				const img = screen.getByAltText(index.toString());
				expect(img).toBeInTheDocument();
				expect(img).toHaveAttribute('src', url);
			});
		});
	});
});
