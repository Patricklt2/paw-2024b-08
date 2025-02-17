<script lang="ts">
	import type * as API from '$lib/types/api';

	import Pagination from '$lib/components/Pagination.svelte';
	import Thread from '$lib/components/Thread.svelte';
	import Toast from '$lib/components/Toast.svelte';

	import { request } from '$lib/modules/api.svelte';
	import { page } from '$app/state';

	import * as m from '$lib/paraglide/messages';
</script>

<div class="flex size-full justify-center py-8">
	<div class="flex w-3/5 flex-col gap-4">
		<Pagination href="/api/v1/threads/">
			{#snippet loading()}
				{#each { length: 5 }}
					<Thread preview />
				{/each}
			{/snippet}

			{#snippet children(resource)}
				{#await request<API.Thread>(resource)}
					<Thread preview />
				{:then thread}
					<Thread {thread} preview />
				{:catch error}
					<Toast message={error.message} --bg-color="red" --color="black" />
				{/await}
			{/snippet}
		</Pagination>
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
