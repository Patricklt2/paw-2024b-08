<script lang="ts" generics="T">
	import type { ResourceLink, Paginated } from '$lib/types/api';
	import { onMount, type Snippet } from 'svelte';

	import { request } from '$lib/modules/api.svelte';
	import { resolve } from '$app/paths';
	import { PUBLIC_API_ORIGIN } from '$env/static/public';
	import { afterNavigate, beforeNavigate } from '$app/navigation';
	import { preserve, restore } from '$lib/modules/statefull.svelte';

	import * as m from '$lib/paraglide/messages';

	interface Props {
		/**
		 * The URL to the first page of the paginated resources.
		 * @note origin and base must not be included.
		 */
		href: ResourceLink;
		/**
		 * The start param.
		 */
		start?: number;
		/**
		 * The limit param.
		 */
		limit?: number;
		/**
		 * The order param.
		 */
		order?: string;
		/**
		 * The search param.
		 */
		search?: string;
		/**
		 * The status param.
		 */
		status?: string;
		/**
		 * The filter param.
		 */
		filter?: string[];
		/**
		 * Custom parameters to append to the URL.
		 */
		params?: Record<string, string | number>;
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
		start = 0,
		limit = 25,
		order,
		search,
		status,
		filter = [],
		params = {},
		auth = false,
		empty = true,
		preserved = false,
		children,
		loading
	}: Props = $props();

	let entries = $state([] as T[]);

	let load = $state(true);
	let done = $state(false);
	let erro = $state(false);

	const req = $derived(!auth ? request : request.auth);

	let next: string | undefined = PUBLIC_API_ORIGIN + resolve(`${href}?start=${start}&limit=${limit}`);
	if (order) next += `&order=${order}`;
	if (search) next += `&search=${search}`;
	if (status) next += `&status=${status}`;
	if (filter.length) next += `&filter=${filter.join('&filter=')}`;
	for (const [key, value] of Object.entries(params)) {
		next += `&${key}=${value}`;
	}

	async function get() {
		if (!next) return;

		console.log('Loading next page');

		// Prevent multiple requests
		const url = next;
		next = undefined;

		load = true;

		try {
			const response = await req<Paginated<T>>(url as ResourceLink);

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

		observer.observe(sentinel!);
	});

	let scrollY: number = $state(0);

	type State = {
		next: string | undefined;
		load: boolean;
		done: boolean;
		entries: T[];
		scrollY: number;
	};

	if (preserved) {
		beforeNavigate(({ from, to }) => {
			preserve(from, to, {
				next,
				load,
				done,
				entries,
				scrollY
			} satisfies State);
		});

		afterNavigate(({ from, to }) => {
			const data = restore<State>(from, to);

			if (data) {
				next = data.next;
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

{#each entries as e}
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

{#if !done}
	<div bind:this={sentinel} class="h-0.5" data-testid="done-test"></div>
{/if}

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
