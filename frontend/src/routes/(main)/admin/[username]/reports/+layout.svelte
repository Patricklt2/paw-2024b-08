<script lang="ts">
	import type { Snippet } from 'svelte';
	import type { LayoutData } from './$types';
	import { page } from '$app/state';
	import { base } from '$app/paths';
	import * as m from '$lib/paraglide/messages.js';

	let currentPath = $derived(page.url.pathname.split('/reports')[1]);
	let userName = $derived(page.url.pathname.split('/admin/')[1].split('/reports')[0]);
	let { data, children }: { data: LayoutData; children: Snippet } = $props();
</script>

<div
	class="flex h-full w-[95%] flex-col items-center justify-start gap-y-4 rounded-4xl bg-white shadow-lg"
>
	<div class="flex h-fit w-full items-center justify-start pt-4 pl-6 gap-x-1">
		<h1 class="text-3xl font-bold">{m.reports_from()} {userName}</h1>
	</div>
	<div
		class="button-grid grid h-fit w-6/7 justify-center gap-x-3 text-center *:h-fit *:w-full
	*:cursor-pointer *:rounded-full *:bg-blue-600 *:py-2 *:text-lg *:font-bold *:text-white *:transition-colors *:hover:bg-blue-700"
	>
		<a href="{base}/admin/{userName}/reports/threads">{m.reports_thread_reports()}</a>
		<a href="{base}/admin/{userName}/reports/answers">{m.reports_answer_reports()}</a>
		<a href="{base}/admin/{userName}/reports/articles">{m.reports_article_reports()}</a>
	</div>
	<div class="items-top flex h-fit w-full justify-start pl-6 text-xl font-bold">
		{#if currentPath === '/threads'}
			<h1>{m.reports_thread_reports()}</h1>
		{:else if currentPath === '/answers'}
			<h1>{m.reports_answer_reports()}</h1>
		{:else if currentPath === '/articles'}
			<h1>{m.reports_article_reports()}</h1>
		{/if}
	</div>
	{@render children()}
</div>

<style>
	.button-grid {
		grid-template-rows: auto;
		grid-template-columns: 33% 33% 33%;
	}
</style>

