import './setup.mock';

import { render, screen, waitFor } from '@testing-library/svelte';
import Pagination from '../../src/lib/components/Pagination.svelte';
import '@testing-library/jest-dom/vitest';
import { describe, test, expect, vi, beforeAll } from 'vitest';
import * as api from '../../src/lib/modules/api.svelte';
import { createRawSnippet } from 'svelte';

describe('Pagination Component', () => {
	beforeAll(() => {
		global.IntersectionObserver = class MockIntersectionObserver implements IntersectionObserver {
			readonly root: Element | Document | null = null;
			readonly rootMargin: string = '';
			readonly thresholds: ReadonlyArray<number> = [];
			private callback: IntersectionObserverCallback;

			constructor(callback: IntersectionObserverCallback, options?: IntersectionObserverInit) {
				this.callback = callback;
				if (options) {
					this.root = options.root || null;
					this.rootMargin = options.rootMargin || '';
					this.thresholds = Array.isArray(options.threshold)
						? options.threshold
						: [options.threshold ?? 0];
				}
			}

			observe = vi.fn((target: Element) => {
				setTimeout(() => {
					this.callback(
						[
							{
								isIntersecting: true,
								target,
								intersectionRatio: 1,
								boundingClientRect: {} as DOMRectReadOnly,
								intersectionRect: {} as DOMRectReadOnly,
								rootBounds: null,
								time: 0
							}
						],
						this
					);
				}, 0);
			});

			unobserve = vi.fn();
			disconnect = vi.fn();
			takeRecords = vi.fn(() => []);
		} satisfies typeof IntersectionObserver;
	});

	test('Pagination renders and calls children with correct items', async () => {
		vi.mocked(api.request).mockImplementation(async () => {
			return {
				results: [
					{ id: 1, title: 'Test Thread' },
					{ id: 2, title: 'Second Thread' }
				],
				_links: {
					next: '/api/threads?start=2&limit=2'
				}
			};
		});

		render(Pagination, {
			props: {
				href: '/api/threads/',
				type: 'threads',
				children: createRawSnippet<[any]>((data) => ({
					render() {
						return `<div>${data().title}</div>`;
					}
				})),
				loading: createRawSnippet(() => ({
					render() {
						return '<div>Loading...</div>';
					}
				}))
			}
		});

		await waitFor(() => {
			expect(screen.getByText('Test Thread')).toBeInTheDocument();
			expect(screen.getByText('Second Thread')).toBeInTheDocument();
		});
	});

	test('Pagination stops observer on last page', async () => {
		vi.mocked(api.request).mockResolvedValueOnce({
			results: [{ id: 1, title: 'Test Thread' }],
			_links: {}
		});

		render(Pagination, {
			props: {
				href: '/api/threads/',
				type: 'threads',
				children: createRawSnippet<[any]>((data) => ({
					render() {
						return `<div>${data().title}</div>`;
					}
				})),
				loading: createRawSnippet(() => ({
					render() {
						return '<div>Loading...</div>';
					}
				}))
			}
		});

		await waitFor(() => {
			const sentinel = screen.getByTestId('done-test');
			expect(sentinel).not.toHaveClass('h-0.5');
		});
	});
});