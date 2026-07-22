<script lang="ts">
	import type { LayoutProps } from './$types';

	import { page } from '$app/state';
	import { resolve } from '$app/paths';

	import * as m from '$lib/paraglide/messages.js';

	let { children }: LayoutProps = $props();

	let currentPath = $derived(page.url.pathname.split('/reports')[1]);
</script>

<div
	class="flex h-full w-[95%] flex-col items-center justify-start gap-y-4 rounded-4xl bg-white shadow-lg dark:bg-slate-800 dark:text-gray-200 dark:shadow-black/20"
>
	<div class="flex h-fit w-full items-center justify-start pt-4 pl-6">
		<h1 class="text-3xl font-bold dark:text-gray-100">{m.reports_title()}</h1>
	</div>
	<div
		class="button-grid grid h-fit w-6/7 justify-center gap-x-3 text-center *:h-fit *:w-full
	*:cursor-pointer *:rounded-full *:bg-blue-600 *:py-2 *:text-lg *:font-bold *:text-white *:transition-colors *:hover:bg-blue-700
	dark:*:bg-sky-700 dark:*:hover:bg-sky-600"
	>
		<a href={resolve('/admin/reports/threads')}>{m.reports_thread_reports()}</a>
		<a href={resolve('/admin/reports/answers')}>{m.reports_answer_reports()}</a>
		<a href={resolve('/admin/reports/articles')}>{m.reports_article_reports()}</a>
	</div>
	<div class="items-top flex h-fit w-full justify-start pl-6 text-xl font-bold">
		{#if currentPath === '/threads'}
			<h1 class="dark:text-sky-400">{m.reports_thread_reports()}</h1>
		{:else if currentPath === '/answers'}
			<h1 class="dark:text-sky-400">{m.reports_answer_reports()}</h1>
		{:else if currentPath === '/articles'}
			<h1 class="dark:text-sky-400">{m.reports_article_reports()}</h1>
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
