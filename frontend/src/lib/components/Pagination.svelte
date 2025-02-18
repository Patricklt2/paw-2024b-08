<script lang="ts">
	import type { ResourceLink, Paginated, Resources } from '$lib/types/api';
	import { onMount, type Snippet } from 'svelte';

	import { request } from '$lib/modules/api.svelte';
	import { base } from '$app/paths';
	import { PUBLIC_API_ORIGIN } from '$env/static/public';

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
		 * The filter param.
		 */
		filter?: string;
		/**
		 * Wether the user must be authenticated to fetch the resources.
		 */
		auth?: boolean;
		/**
		 * The component to render per element.
		 */
		children: Snippet<[ResourceLink]>;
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
		filter,
		auth = false,
		children,
		loading
	}: Props = $props();

	let urls = $state([] as ResourceLink[]);

	let done = $state(false);

	let next: string | undefined = `${PUBLIC_API_ORIGIN}${base}${href}?start=${start}&limit=${limit}`;
	if (order) next += `&order=${order}`;
	if (filter) next += `&filter=${filter}`;

	async function load() {
		if (!next) return;

		// Prevent multiple requests
		const url = next;
		next = undefined;

		try {
			const req = !auth ? request : request.auth;
			const response = await req<Paginated<Resources>>(url as ResourceLink);
			urls.push(...response.results);
			next = response._links.next;
		} catch (e) {
			console.error(e);
			throw e;
		} finally {
			if (!next) {
				observer.disconnect();
				done = true;
			}

			promise = undefined;
		}
	}

	// Initial load
	let promise: Promise<void> | undefined = $state(load());

	let sentinel: HTMLElement | null = $state(null);
	let observer: IntersectionObserver;
	onMount(() => {
		observer = new IntersectionObserver(
			(entries) => {
				if (entries[0].isIntersecting) {
					promise = load();
				}
			},
			{
				root: null,
				rootMargin: '100px',
				threshold: 1.0
			}
		);

		observer.observe(sentinel!);
	});
</script>

{#each urls as url}
	{@render children(url)}
{/each}

{#if !done}
	<div bind:this={sentinel} class="h-0.5"></div>
{/if}

{#await promise}
	{@render loading()}
{:catch}
	<p>Failed to fetch next page</p>
{/await}
