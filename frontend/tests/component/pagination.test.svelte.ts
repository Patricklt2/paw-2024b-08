import { render, screen, waitFor } from '@testing-library/svelte';
import Pagination from '../../src/lib/components/Pagination.svelte';
import '@testing-library/jest-dom/vitest';
import { describe, test, expect, vi, beforeAll } from 'vitest';
import * as api from '../../src/lib/modules/api.svelte';
import {createRawSnippet, tick} from 'svelte';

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
			});

			unobserve = vi.fn();
			disconnect = vi.fn();
			takeRecords = vi.fn(() => []);
		} satisfies typeof IntersectionObserver;
	});

	// const childrenMock = vi.fn();

	test('Pagination renders and calls children with correct items', async () => {
		// mock api request
		vi.mocked(api.request).mockResolvedValueOnce({
			results: [
				{ id: 1, title: 'Test Thread' },
				{ id: 2, title: 'Second Thread' }
			],
			_links: {
				self: '/api/threads?start=0&limit=2',
				next: '/api/threads?start=2&limit=2'
			}
		});

		render(Pagination, {
			props: {
				href: '/api/threads/',
				children: createRawSnippet(() => ({
					render() {
						return '<div data-testid="test-thread">Test Thread</div>';
					}
				})),
				loading: createRawSnippet(() => ({
					render() {
						return '<div>Loading...</div>';
					}
				}))
			}
		});

		// Wait for the childrenMock calls to happen
		// await waitFor(() => {
		// 	expect(childrenMock).toHaveBeenCalledTimes(2);
		// });

		// Assert calls contain expected objects
		// expect(childrenMock.mock.calls[0][0]).toMatchObject({
		// 	id: 1,
		// 	title: 'Test Thread'
		// });
		// expect(childrenMock.mock.calls[1][0]).toMatchObject({
		// 	id: 2,
		// 	title: 'Second Thread'
		// });

		// Assert rendered DOM contains titles
		expect(screen.getByText('Loading...')).toBeInTheDocument();

		await tick();

		expect(screen.getAllByTestId("test-thread").length).toBeGreaterThanOrEqual(2);
		// expect(screen.getByText('Second Thread')).toBeInTheDocument();
	});

	test('Pagination stops observer on last page', async () => {
		// mock api request
		vi.mocked(api.request).mockResolvedValueOnce({
			results: [
				{ id: 1, title: 'Test Thread' },
				{ id: 2, title: 'Second Thread' }
			],
			_links: {
				self: '/api/threads?start=0&limit=2'
			}
		});

		render(Pagination, {
			props: {
				href: '/api/threads/',
				children: createRawSnippet(() => ({
					render() {
						return '<div>Test Thread</div>';
					}
				})),
				loading: createRawSnippet(() => ({
					render() {
						return '<div>Loading...</div>';
					}
				}))
			}
		});

		// Wait for the childrenMock calls to happen
		// await waitFor(() => {
		// 	expect(childrenMock).toHaveBeenCalledTimes(2);
		// });

		// Assert calls contain expected objects
		// expect(childrenMock.mock.calls[0][0]).toMatchObject({
		// 	id: 1,
		// 	title: 'Test Thread'
		// });
		// expect(childrenMock.mock.calls[1][0]).toMatchObject({
		// 	id: 2,
		// 	title: 'Second Thread'
		// });

		// Assert rendered DOM contains titles
		const aux = screen.getByTestId("done-test")
		await tick()
		expect(aux).not.toBeInTheDocument();
		// expect(screen.getByText('Second Thread')).toBeInTheDocument();
	});
});
