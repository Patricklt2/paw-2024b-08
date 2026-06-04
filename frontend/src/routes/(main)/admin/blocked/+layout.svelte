<script lang="ts">
	import type { LayoutProps } from './$types';

	import { page } from '$app/state';
	import { base } from '$app/paths';

	import * as m from '$lib/paraglide/messages.js';

	let { children }: LayoutProps = $props();

	let currentPath = $derived(page.url.pathname.split('/blocked')[1]);
</script>

<div
	class="flex h-full w-[95%] flex-col items-center justify-start gap-y-4 rounded-4xl bg-white shadow-lg dark:bg-slate-800 dark:shadow-black/20 dark:text-gray-200"
>
	<div class="flex h-fit w-full items-center justify-start pt-4 pl-6">
		<h1 class="text-3xl font-bold dark:text-gray-100">{m.blocked_title()}</h1>
	</div>
	<div
		class="button-grid grid h-fit w-6/7 justify-center gap-x-3 text-center *:h-fit *:w-full
	*:cursor-pointer *:rounded-full *:bg-blue-600 *:py-2 *:text-lg *:font-bold *:text-white *:transition-colors *:hover:bg-blue-700 dark:*:bg-sky-700 dark:*:hover:bg-sky-600"
	>
		<a href="{base}/admin/blocked/threads">{m.blocked_threads()}</a>
		<a href="{base}/admin/blocked/answers">{m.blocked_answers()}</a>
		<a href="{base}/admin/blocked/articles">{m.blocked_articles()}</a>
	</div>
	<div class="items-top flex h-fit w-full justify-start pl-6 text-xl font-bold">
		{#if currentPath === '/threads'}
			<h1>{m.blocked_threads()}</h1>
		{:else if currentPath === '/answers'}
			<h1>{m.blocked_answers()}</h1>
		{:else if currentPath === '/articles'}
			<h1>{m.blocked_articles()}</h1>
		{/if}
	</div>
	{@render children()}
</div>

<style>
	.button-grid {
		grid-template-rows: auto;
		grid-template-columns: 33% 33% 33%;
	}

	@media (prefers-color-scheme: dark) {
        :global(.separator) {
            background-color: #334155 !important; /* slate-700 */
        }
    }
</style>
