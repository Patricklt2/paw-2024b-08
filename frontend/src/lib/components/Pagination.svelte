<script lang="ts" generics="T">
	import type { Paginated } from '$lib/types/api';
	import { onMount, untrack, type Snippet } from 'svelte';

	import { request } from '$lib/modules/api.svelte';
	import { resolve } from '$app/paths';
	import { PUBLIC_API_ORIGIN } from '$env/static/public';
	import { afterNavigate, beforeNavigate } from '$app/navigation';
	import { preserve, restore } from '$lib/modules/statefull.svelte';

	import * as m from '$lib/paraglide/messages';
	import { SvelteURL } from 'svelte/reactivity';
	import { navigating } from '$app/state';

	interface Props {
		/**
		 * The URL to the first page of the paginated resources.
		 * @note origin and base must not be included.
		 */
		href: `/${string}`;
		/**
		 * Custom parameters to append to the URL.
		 */
		params?: Record<string, string | string[] | number | number[] | null | undefined>;
		/**
		 * The content type of the resources to fetch.
		 */
		type: keyof typeof import('$lib/modules/api.svelte').ContentTypes;
		/**
		 * Wether the user must be authenticated to fetch the resources.
		 */
		auth?: boolean;
		/**
		 * Wether to render the empty state when there are no resources.
		 */
		empty?: boolean;
		/**
		 * Wether to preserve the pagination state on back navigation.
		 *
		 * @note This variable is NOT reactive.
		 */
		preserved?: boolean;
		/**
		 * The component to render per element.
		 */
		children: Snippet<[T]>;
		/**
		 * The loading component to render while fetching the next page.
		 */
		loading: Snippet;
	}

	let {
		href,
		params = {},
		type,
		auth = false,
		empty = true,
		preserved = false,
		children,
		loading
	}: Props = $props();

	let next: URL | undefined = $state();
	let entries = $state([] as T[]);

	let load = $state(true);
	let done = $state(false);
	let erro = $state(false);

	const req = $derived(!auth ? request : request.auth);

	let sentinel: HTMLElement | null = $state(null);
	let observer: IntersectionObserver;

	onMount(() => {
		observer = new IntersectionObserver(
			(entries) => {
				if (entries[0].isIntersecting) get();
			},
			{
				root: null,
				rootMargin: '100px',
				threshold: 1.0
			}
		);

		return () => {
			try {
				observer.disconnect();
			} catch {
				console.warn('Pagination: failed to disconnect observer on unmount');
			}
		};
	});

	// Reset state on href, params, type or auth change
	$effect(() => {
		// eslint-disable-next-line @typescript-eslint/no-unused-expressions
		href;
		// eslint-disable-next-line @typescript-eslint/no-unused-expressions
		params;
		// eslint-disable-next-line @typescript-eslint/no-unused-expressions
		type;
		// eslint-disable-next-line @typescript-eslint/no-unused-expressions
		auth;

		if (navigating?.type !== 'popstate') {
			entries = [];

			load = true;
			done = false;
			erro = false;

			next = new SvelteURL(href.startsWith('http') ? href : PUBLIC_API_ORIGIN + resolve(href));
			for (const [key, values] of Object.entries(params)) {
				if (!values) continue;
				[values].flat().forEach((v) => untrack(() => next?.searchParams.append(key, v.toString())));
			}
		}

		observer.disconnect();
		if (sentinel && untrack(() => !done)) observer.observe(sentinel!);
	});

	async function get() {
		if (!next) return;

		console.log('Loading next page');

		// Prevent multiple requests
		const url = next;
		next = undefined;

		load = true;

		try {
			const response = await req<Paginated<T>>(url, { type, subtype: 'list' });
			entries.push(...response.results);
			next = response._links?.next;
		} catch (e) {
			console.error(e);
			erro = true;
			throw e;
		} finally {
			load = false;

			if (!next) {
				observer.disconnect();
				done = true;
			}
		}
	}

	let scrollY: number = $state(0);

	type State = {
		next: string | undefined;
		load: boolean;
		done: boolean;
		entries: T[];
		scrollY: number;
	};

	// svelte-ignore state_referenced_locally
	if (preserved) {
		beforeNavigate(({ from, to }) => {
			preserve(from, to, {
				next: $state.snapshot(next),
				load,
				done,
				entries: $state.snapshot(entries) as T[],
				scrollY
			} satisfies State);
		});

		afterNavigate(({ from, to, type }) => {
			if (type !== 'popstate') return;

			const data = restore<State>(from, to);

			if (data) {
				next = data.next ? new SvelteURL(data.next) : undefined;
				load = data.load;
				done = data.done;
				entries = data.entries;

				// Nasty
				setTimeout(() => (scrollY = data.scrollY), 500);
			}
		});
	}
</script>

<svelte:window bind:scrollY />

{#each entries as e, i (i)}
	{@render children(e)}
{:else}
	{#if empty && done}
		<div class="flex flex-col items-center">
			<h3 class="text-lg font-bold">{m.pagination_empty()}</h3>
			<img
				src="https://cdn.dribbble.com/users/331307/screenshots/4688503/robot-drib.gif"
				alt="No results found"
			/>
		</div>
	{/if}
{/each}

<div bind:this={sentinel} class={{ 'h-0.5': !done }} data-testid="done-test"></div>

{#if load}
	{@render loading()}
{/if}

{#if erro}
	<!-- TODO: Error handling -->
	<!-- {@render error()} -->
{/if}

<style>
	img {
		--s: 40px;
		--w: 250px;
		--c: #59a2a7;
		width: round(var(--w), 2 * var(--s));
		aspect-ratio: 1;
		object-fit: cover;
		padding: var(--s);
		border-radius: calc(1.5 * var(--s));
		--R: calc(var(--s) / sqrt(2)) at;
		--g: radial-gradient(var(--R) 50%, var(--c) calc(100% - 1px), #0000) 0 0 / calc(2 * var(--s))
			calc(2 * var(--s));
		--_c: #0000 100%, var(--c) calc(100% + 1px);
		--_b: calc(2 * var(--s)) calc(51% - var(--s) / 2) repeat-x;
		background:
			var(--g),
			radial-gradient(var(--R) 50% calc(100% + var(--s) / 2), var(--_c)) var(--s)
				calc(100% - var(--s) / 2) / var(--_b),
			radial-gradient(var(--R) 50% calc(var(--s) / -2), var(--_c)) var(--s) calc(var(--s) / 2) /
				var(--_b);
		--_m: var(--s) / calc(51% - var(--s) / 2) calc(2 * var(--s)) repeat-y;
		mask:
			var(--g),
			radial-gradient(var(--R) calc(100% + var(--s) / 2) 50%, var(--_c)) calc(100% - var(--s) / 2)
				var(--_m),
			radial-gradient(var(--R) calc(var(--s) / -2) 50%, var(--_c)) calc(var(--s) / 2) var(--_m);
	}
</style>
