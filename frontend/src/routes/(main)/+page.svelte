<script lang="ts">
	import type { PageProps } from './$types';
	import type * as API from '$lib/types/api';

	import Thread from '$lib/components/Thread.svelte';
	import Toast from '$lib/components/Toast.svelte';

	import { request } from '$lib/modules/api.svelte';
	import { page } from '$app/state';

	import * as m from '$lib/paraglide/messages';

	let { data }: PageProps = $props();
</script>

<div class="flex size-full justify-center py-8">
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

{#if page.url.searchParams.has('created')}
	<Toast message={m.landing_toast_signup()} --bg-color="#1D4ED8" --color="white" />
{/if}

{#if page.url.searchParams.has('verified')}
	<Toast message={m.landing_toast_verified()} --bg-color="#16A34A" --color="white" />
{/if}

{#if page.url.searchParams.has('deleted')}
	<Toast message={m.landing_toast_deleted()} --bg-color="#1D4ED8" --color="white" />
{/if}
