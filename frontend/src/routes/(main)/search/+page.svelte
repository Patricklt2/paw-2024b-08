<script lang="ts">
	import type { PageProps } from './$types';
	import type * as API from '$lib/types/api';

	import Pagination from '$lib/components/Pagination.svelte';
	import Thread from '$lib/components/Thread.svelte';
	import MultiSelect from 'svelte-multiselect';

	import { page } from '$app/state';

	import * as m from '$lib/paraglide/messages';
	import { beforeNavigate } from '$app/navigation';

	const { data }: PageProps = $props();
	// Intentional non-mutable data
	// svelte-ignore state_referenced_locally
	const { tags } = data;

	const options = $derived(tags.map((tag) => ({ label: m.tags({ tag }), value: tag })));
	let selected = $derived(
		tags
			.filter((o) => page.url.searchParams.getAll('filter').includes(o))
			.map((tag) => ({ label: m.tags({ tag }), value: tag }))
	);

	const filter = $derived(selected.map((o) => o.value));
	const search = $derived(data.searchbar.form()?.search ?? undefined);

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
			{#key filter}
				{#key search}
					<Pagination href="/api/threads/" {filter} {search} preserved>
						{#snippet loading()}
							{#each { length: 5 }}
								<Thread preview />
							{/each}
						{/snippet}

						{#snippet children(thread: API.Thread)}
							<Thread {thread} preview />
						{/snippet}
					</Pagination>
				{/key}
			{/key}
		{:else}
			<h3 class="font-bold">{m.search_something()}</h3>
		{/if}
	</div>
</div>
