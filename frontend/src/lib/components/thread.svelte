<script lang="ts">
	import type * as API from '$lib/types/api';

	import { request } from '$lib/modules/api';
	import { base } from '$app/paths';

	interface Params {
		/** Whether to show a preview of the thread (shorter body) */
		preview: boolean;
		/** The thread to display (undefined or null if loading) */
		thread?: API.Thread | null;
	}

	let { thread, preview = false }: Params = $props();

	const hang = new Promise(() => null);
	let user = $derived(thread ? request<API.User>(thread.user) : null);
	let meta = $derived(thread ? request<API.ThreadMetadata>(thread.meta) : hang);
</script>

{#if preview}
	<a
		href="{base}/thread/{thread?.id}"
		class="thread grid h-full w-full gap-y-2 rounded-2xl bg-white p-4 shadow-lg"
		style:--body-size="minmax(auto, 6rem)"
	>
		{@render inner()}
	</a>
{:else}
	<div
		class="thread grid h-full w-full gap-y-2 rounded-2xl bg-white p-4 shadow-lg"
		style:--body-size="1fr"
	>
		{@render inner()}
	</div>
{/if}

{#snippet inner()}
	<div class="col-span-2 w-full px-4">
		{#if !thread}
			<div class="flex h-full flex-col justify-center gap-4 py-2 motion-safe:animate-pulse">
				<div class="h-3 w-full rounded-full bg-gray-200 dark:bg-gray-700"></div>
				<div class="h-3 w-3/5 rounded-full bg-gray-200 dark:bg-gray-700"></div>
			</div>
		{:else}
			<h3 class="overflow-hidden text-lg font-bold break-words">{thread.title}</h3>
		{/if}
	</div>
	<div class="col-start-3 flex justify-end">
		<svg
			xmlns="http://www.w3.org/2000/svg"
			fill="none"
			viewBox="0 0 24 24"
			stroke-width="1.5"
			stroke="currentColor"
			class="size-8 rounded-full p-2 transition-colors hover:bg-gray-100 dark:hover:bg-gray-800"
		>
			<path
				stroke-linecap="round"
				stroke-linejoin="round"
				d="M12 6.75a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5ZM12 12.75a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5ZM12 18.75a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5Z"
			/>
		</svg>
	</div>
	<div class="col-span-full row-start-2 w-full pl-4">
		{#if !thread}
			<div class="flex h-full flex-col justify-center gap-2 pr-4 motion-safe:animate-pulse">
				<div class="h-3 w-full rounded-full bg-gray-200 dark:bg-gray-700"></div>
				<div class="h-3 w-full rounded-full bg-gray-200 dark:bg-gray-700"></div>
				<div class="h-3 w-3/5 rounded-full bg-gray-200 dark:bg-gray-700"></div>
			</div>
		{:else if preview}
			<div class="relative h-full overflow-hidden">
				<p class="ml-2 h-full overflow-y-hidden break-words">
					{thread.body}
				</p>
				<div class="blurrer absolute bottom-0 w-full">
					{#each new Array(20).fill(null).map((_, i) => (i + 1) * 0.1) as blur}
						<div class="h-1 w-[110%]" style:--blur="{blur}px"></div>
					{/each}
				</div>
			</div>
		{:else}
			<p class="h-full break-words">
				{thread.body}
			</p>
		{/if}
	</div>
	<div class="row-start-3">
		<div class="flex h-full w-full items-center gap-2 pl-2">
			{#each thread?.tags ?? [] as tag}
				<span class="rounded border bg-blue-300">{tag}</span>
			{/each}
		</div>
	</div>
	<div class="col-span-2 col-start-2 row-start-3">
		<div class="flex h-full w-full flex-col items-end justify-center">
			<!-- TODO: Rather than using thread for availability, {#await user}
				
			{:then } 
				
			{/await} -->
			{#if !thread}
				<div
					class="flex h-full w-full items-center justify-center gap-4 py-2 motion-safe:animate-pulse"
				>
					<div class="h-3 w-full rounded-full bg-gray-200 dark:bg-gray-700"></div>
					<div class="h-11 w-16 rounded-full bg-gray-200 dark:bg-gray-700"></div>
				</div>
			{:else}
				{new Date().toLocaleDateString()}
			{/if}
		</div>
	</div>
{/snippet}

<style>
	.thread {
		grid-template-columns: 1fr 9rem 3rem;
		grid-template-rows: auto var(--body-size) 3.5rem;
	}

	.blurrer > * {
		backdrop-filter: blur(var(--blur));
		margin-left: -5%;
	}
</style>
