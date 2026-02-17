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

	const options = $derived(
		(tags as TagsInputs['tag'][]).map((tag) => ({ label: m.tags({ tag }), value: tag }))
	);

	let selected = $derived(
		(tags as TagsInputs['tag'][])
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

<div class="flex w-full flex-col items-center gap-6 px-64 py-8">
	<div class="flex bg-white">
		<MultiSelect bind:selected {options} allowEmpty placeholder="Tags" />
	</div>
	<div class="flex w-full flex-col items-center gap-6">
		{#if search?.length || filter.length}
			<Pagination
				href="/api/threads/"
				type="thread"
				params={{ filter, search }}
				preserved={!search}
			>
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
			<h3 class="font-bold">{m.search_something()}</h3>
		{/if}
	</div>
</div>
