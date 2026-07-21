<script lang="ts">
	import type { PageProps } from './$types';
	import type * as API from '$lib/types/api';
	import type { TagsInputs } from '$lib/paraglide/messages';

	import Pagination from '$lib/components/Pagination.svelte';
	import Thread from '$lib/components/Thread.svelte';
	import MultiSelect from 'svelte-multiselect';

	import { page } from '$app/state';
	import { beforeNavigate, pushState } from '$app/navigation';
	import { untrack } from 'svelte';

	import * as m from '$lib/paraglide/messages';

	const { data }: PageProps = $props();
	// Intentional non-mutable data
	// svelte-ignore state_referenced_locally
	const { tags } = data;

    const tagList = tags.map((t) => t.tag) as TagsInputs['tag'][];

	const options = $derived(
		tagList.map((tag) => ({ label: m.tags({ tag }), value: tag }))
	);

	let selected = $derived(
		tagList
			.filter((o) => page.url.searchParams.getAll('filter').includes(o))
			.map((tag) => ({ label: m.tags({ tag }), value: tag }))
	);

	const filter = $derived(selected.map((o) => o.value));
	const search = $derived(
		data.searchbar.form()?.search ?? page.url.searchParams.get('search') ?? undefined
	);

	let first = true;
	$effect(() => {
		// eslint-disable-next-line @typescript-eslint/no-unused-expressions
		selected;
		console.log('selected changed');

		if (first) {
			first = false;
			return;
		}

		const params = untrack(() => page.url.searchParams);

		const active = params.getAll('filter');
		if (active.length === filter.length) {
			// Assume no change
			return;
		}

		params.delete('filter');
		untrack(() => filter).forEach((tag) => params.append('filter', tag));

		console.log('pushState', page.url.toString());
		pushState(page.url, {});
	});

	beforeNavigate(({ to }) => {
		console.log(to);
		if (to?.route.id !== '/(main)/search') {
			console.log('reset');
			data.searchbar.reset();
		}
	});
</script>

<div class="flex w-full flex-col items-center gap-6 px-64 py-8 dark:text-gray-200">
	<div class="multiselect-wrapper flex">
		<MultiSelect bind:selected {options} allowEmpty placeholder="Tags" />
	</div>
	<div class="flex w-full flex-col items-center gap-6">
		{#if search?.length || filter.length}
			<Pagination href="/api/threads/" type="thread" params={{ filter, search }} preserved>
				{#snippet loading()}
					{#each { length: 5 }}
						<Thread preview />
					{/each}
				{/snippet}

				{#snippet children(thread: API.Thread)}
					<Thread {thread} preview />
				{/snippet}
			</Pagination>
		{:else}
			<h3 class="font-bold text-gray-500 dark:text-gray-400">{m.search_something()}</h3>
		{/if}
	</div>
</div>

<style>
    /* Light mode */
    :global(.multiselect-wrapper) {
        --sms-bg: var(--color-white);
        --sms-border: 2px solid var(--color-gray-200);
        --sms-border-radius: 1rem;
        --sms-padding: 0.5rem;
        --sms-focus-border: 2px solid var(--color-sky-600);
        --sms-options-bg: var(--color-white);
        --sms-options-border-radius: 0.5rem;
        --sms-active-bg: var(--color-gray-100);
    }

    /* Dark mode */
    @media (prefers-color-scheme: dark) {
        :global(.multiselect-wrapper) {
            --sms-bg: var(--color-slate-800);
            --sms-border: 2px solid var(--color-slate-600);
            --sms-text-color: var(--color-gray-200);
            --sms-options-bg: var(--color-slate-800);
            --sms-selected-bg: var(--color-slate-600);
            --sms-selected-text-color: var(--color-gray-200);
            --sms-active-bg: var(--color-slate-700);
            --sms-focus-border: 2px solid var(--color-sky-400);
            --sms-placeholder-color: var(--color-gray-400);
        }
    }
</style>