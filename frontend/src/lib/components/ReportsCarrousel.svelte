<script lang="ts">
	import type * as API from '$lib/types/api';

	import Pagination from '$lib/components/Pagination.svelte';
	import UserReports from '$lib/components/UserReports.svelte';

	import * as m from '$lib/paraglide/messages.js';

	interface Props {
		contentType?: string;
	}

	let { contentType }: Props = $props();
</script>

<div class="mb-3 flex h-full w-full flex-col gap-y-2 pl-6">
	<Pagination
		href="/api/reports/{contentType}"
		type="report"
		params={{ status: 'open' }}
		auth
		preserved
	>
		{#snippet loading()}
			{#each { length: 5 }}
				<h1>{m.loading()}</h1>
			{/each}
		{/snippet}

		{#snippet children(report: API.Report)}
			<UserReports {report} />
			<!-- <Toast message={error.message} --bg-color="red" --color="black" /> -->
		{/snippet}
	</Pagination>
</div>
