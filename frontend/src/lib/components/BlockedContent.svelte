<script lang="ts">
	import { base } from '$app/paths';
	import { request } from '$lib/modules/api.svelte';
	import * as API from '$lib/types/api';
	import Toast from './Toast.svelte';
	import * as m from '$lib/paraglide/messages.js';

	interface Params {
		/** The user to display (undefined or null if loading) */
		report?: API.Report | null;
	}

	let { report }: Params = $props();

	const userData = $derived(request<API.User>(report?.links.user ?? null, { type: 'user' }));
</script>

<div class="justify-top flex size-full flex-col gap-y-2 pl-4 dark:text-gray-200">
	{#if !report}
		<h1 data-testid="loading">{m.loading()}</h1>
	{:else}
		{#await userData}
			<h1>{m.loading()}</h1>
		{:then userData}
			<hr class="h-0.5 w-[90%] border-0 bg-gray-300 dark:bg-gray-700" />
			<div class=":*text-md flex gap-x-1">
				<a
					href="{base}/user/{(userData as API.User)?.username}"
					class="cursor-pointer font-bold text-blue-700 dark:text-blue-400"
				>
					{m.reports_report_user()}:</a
				>
				<h1>{(userData as API.User)?.username}</h1>
			</div>

			<div class=":*text-md flex gap-x-1">
				<h1 class="font-bold text-blue-700 dark:text-blue-400">{m.reports_report_reason()}:</h1>
				<h1>{report.body}</h1>
			</div>
		{:catch error}
			<Toast message={error.message} --bg-color="red" --color="black" />
		{/await}
	{/if}
</div>
