<script lang="ts">
	import Pagination from '$lib/components/Pagination.svelte';
	import type { PageData } from './$types';
	import * as API from '$lib/types/api';
	import { request } from '$lib/modules/api.svelte';
	import Toast from '$lib/components/Toast.svelte';
	import * as m from '$lib/paraglide/messages.js';
	import BlockedContent from '$lib/components/BlockedContent.svelte';

	let { data }: { data: PageData } = $props();
</script>

<div class="flex h-full w-full flex-col gap-y-2 pl-6 mb-3">
	<Pagination
		href={'/api/v1/reports/articles?start=0&limit=1000&status=approved' as API.ResourceLink}
		limit={5}
	>
		{#snippet loading()}
			{#each { length: 5 }}
				<h1>{m.loading()}</h1>
			{/each}
		{/snippet}

		{#snippet children(resource)}
			{#await request<API.Report>(resource)}
				<h1>{m.loading()}</h1>
			{:then report}
				<BlockedContent {report} />
			{:catch error}
				<Toast message={error.message} --bg-color="red" --color="black" />
			{/await}
		{/snippet}
	</Pagination>
</div>