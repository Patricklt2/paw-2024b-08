<script lang="ts">
	import type { PageProps } from './$types';
	import type * as API from '$lib/types/api';

	import Thread from '$lib/components/Thread.svelte';

	import { request } from '$lib/modules/api.svelte';

	let { data }: PageProps = $props();
</script>

<div class="my-8 flex size-full justify-center">
	<div class="flex w-3/5 flex-col gap-4">
		{#await data.threads}
			{#each { length: 5 }}
				<Thread preview />
			{/each}
		{:then t}
			{#each t.results as resource}
				{#await request<API.Thread>(resource)}
					<Thread preview />
				{:then thread}
					<Thread {thread} preview />
				{:catch error}
					<p>Failed to load</p>
					<p>{error}</p>
				{/await}
			{/each}
		{:catch error}
			<p>Failed to load</p>
			<p>{error}</p>
		{/await}
	</div>
</div>
