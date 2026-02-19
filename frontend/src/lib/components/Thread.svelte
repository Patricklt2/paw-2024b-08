<script lang="ts">
	import type * as API from '$lib/types/api';

	import Tag from './Tag.svelte';
	import UserBox from './UserBox.svelte';
	import Markdown from './Markdown.svelte';
	import Options from './Options.svelte';

	import * as m from '$lib/paraglide/messages.js';
	import { del, request } from '$lib/modules/api.svelte';
	import { base } from '$app/paths';
	import { goto } from '$app/navigation';
	import { version } from '$app/environment';

	interface Params {
		/** Whether to show a preview of the thread (shorter body and linked) */
		preview?: boolean;
		/** The thread to display (undefined or null if loading) */
		thread?: API.Thread | null;
	}

	let { thread, preview = false }: Params = $props();

	let user = $derived(request<API.User>(thread?.links.user ?? null, { type: 'user' }));
	let meta = $derived(
		request<API.ThreadMetadata>(thread?.links.meta ?? null, { type: 'thread', subtype: 'meta' })
	);
	let comm = $derived(
		thread
			? thread.links.community
				? request<API.Community>(thread.links.community, { type: 'community' })
				: Promise.resolve()
			: request(null)
	) as Promise<API.Community | undefined>;

	let showOptions: boolean = $state(false);

	async function remove() {
		if (!thread) return;

		try {
			await del(thread.links.self);
			await goto(`${base}?deleted`);
		} catch (e) {
			console.error(e);
		}
	}
</script>

{#if showOptions}
	<Options
		resource="threads/{thread?.id}"
		ondelete={remove}
		onclose={() => (showOptions = false)}
	/>
{/if}

{#if preview}
	<a
		href={thread ? `${base}/thread/${thread.id}` : '#'}
		class="size-full"
		style:--body-size="clamp(auto, auto, 6rem)"
		aria-disabled={!thread}
		data-testid="preview-test"
	>
		{@render inner()}
	</a>
{:else}
	<div class="contents size-full" style:--body-size="1fr">
		{@render inner()}
	</div>
{/if}

{#snippet inner()}
	<article class="thread grid size-full gap-y-2 rounded-2xl bg-white p-4 shadow-lg">
		<div class="col-span-2 w-full px-4">
			{#if !thread}
				<div
					class="flex h-full flex-col justify-center gap-4 py-2 motion-safe:animate-pulse"
					data-testid="loading-thread-test"
				>
					<div class="h-3 w-full rounded-full bg-gray-200 dark:bg-gray-700"></div>
					<div class="h-3 w-3/5 rounded-full bg-gray-200 dark:bg-gray-700"></div>
				</div>
			{:else}
				<div class="flex gap-4">
					<img
						src="{base}/cached/ticks/{thread.links.correct ? 'solved' : 'pending'}.png?v={version}"
						alt={thread.links.correct ? 'Solved' : 'Pending'}
						class="mt-2 size-8"
					/>
					<h3 class="overflow-hidden pt-2 text-2xl font-bold wrap-break-word text-sky-800">
						{thread.title}
					</h3>
					{#await meta then data}
						{#if data.closed}
							<div class="flex pt-3.5">
								<svg
									xmlns="http://www.w3.org/2000/svg"
									viewBox="0 0 20 20"
									fill="currentColor"
									class="size-5 fill-gray-600"
									data-testid="closed-test"
								>
									<path
										fill-rule="evenodd"
										d="M10 1a4.5 4.5 0 0 0-4.5 4.5V9H5a2 2 0 0 0-2 2v6a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-6a2 2 0 0 0-2-2h-.5V5.5A4.5 4.5 0 0 0 10 1Zm3 8V5.5a3 3 0 1 0-6 0V9h6Z"
										clip-rule="evenodd"
									/>
								</svg>
							</div>
						{/if}

						<div class="flex items-center pt-3 gap-1.5 text-gray-500" title="Responses">
							<svg 
								xmlns="http://www.w3.org/2000/svg" 
								viewBox="0 0 20 20" 
								fill="currentColor" 
								class="size-5"
							>
								<path fill-rule="evenodd" d="M10 2c-5.523 0-10 4.03-10 9s4.477 9 10 9a9.96 9.96 0 0 0 4.636-1.138l4.484 1.345a1 1 0 0 0 1.226-1.226l-1.345-4.484A9.96 9.96 0 0 0 20 11c0-4.97-4.477-9-10-9ZM4 11a1 1 0 1 1 2 0 1 1 0 0 1-2 0Zm5-1a1 1 0 1 0 0 2 1 1 0 0 0 0-2Zm5 1a1 1 0 1 1 2 0 1 1 0 0 1-2 0Z" clip-rule="evenodd" />
							</svg>
							<span class="font-bold text-lg/none">{data.answers}</span>
						</div>
					{/await}
				</div>
			{/if}
		</div>
		<div class="col-start-3 flex justify-end">
			<!-- svelte-ignore a11y_no_static_element_interactions -->
			<!-- svelte-ignore a11y_click_events_have_key_events -->
			<svg
				xmlns="http://www.w3.org/2000/svg"
				fill="none"
				viewBox="0 0 24 24"
				stroke-width="1.5"
				stroke="currentColor"
				class="size-8 cursor-pointer rounded-full p-2 transition-colors hover:bg-slate-300 dark:hover:bg-gray-800"
				onclick={(e) => {
					e.preventDefault();
					e.stopPropagation();
					showOptions = true;
				}}
				data-testid="test-options"
			>
				<path
					stroke-linecap="round"
					stroke-linejoin="round"
					d="M12 6.75a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5ZM12 12.75a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5ZM12 18.75a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5Z"
				/>
			</svg>
		</div>
		<div class="col-span-full row-start-2 w-full px-4">
			{#if !thread}
				<div class="flex h-full flex-col justify-center gap-2 pr-4 motion-safe:animate-pulse">
					<div class="h-3 w-full rounded-full bg-gray-200 dark:bg-gray-700"></div>
					<div class="h-3 w-full rounded-full bg-gray-200 dark:bg-gray-700"></div>
					<div class="h-3 w-3/5 rounded-full bg-gray-200 dark:bg-gray-700"></div>
				</div>
			{:else if preview}
				{@const lines = thread.body.slice(0, 448).split('\n')}
				<div class="relative h-full overflow-hidden">
					<p class="ml-2 overflow-y-hidden text-lg/tight wrap-break-word">
						{#each lines.slice(0, 4) as s, i (i)}
							{s}<br />
						{/each}
					</p>
					{#if thread.body.length > 256 || lines.length > 2}
						<div class="blurrer absolute bottom-0 w-full">
							{#each { length: 20 }, i}
								<div class="h-1 w-[110%]" style:--blur="{(i + 1) * 0.1}px"></div>
							{/each}
						</div>
					{/if}
				</div>
			{:else}
				{@const value = `${thread.body}\n\n${thread.links.images.map((url, i) => `![${i}](${url})`).join('\n')}`}
				<Markdown {value} />
			{/if}
		</div>
		<div class="row-start-3">
			<div class="flex size-full flex-wrap items-center gap-2 pl-4">
				{#if !thread}
					{#each { length: 3 }}
						<Tag />
					{/each}
				{:else}
					{#each thread.tags as tag (tag)}
						<Tag {tag} />
					{/each}
				{/if}
			</div>
		</div>
		<div class="col-span-2 col-start-2 row-start-3">
			<div class="flex size-full flex-col items-end justify-center">
				{#if !thread}
					<UserBox />
				{:else}
					{@const subtitle = new Date(thread.created_at).toLocaleDateString()}

					{#await Promise.all([user, comm])}
						<UserBox {subtitle} />
					{:then [user, community]}
						<UserBox {user} {community} {subtitle} />
					{:catch error}
						<UserBox subtitle={`${m.error()} ${error}`} />
					{/await}
				{/if}
			</div>
		</div>
	</article>
{/snippet}

<style>
	.thread {
		grid-template-columns: 1fr auto 3rem;
		grid-template-rows: auto var(--body-size) 3.5rem;
	}

	.blurrer > * {
		backdrop-filter: blur(var(--blur));
		margin-left: -5%;
	}
</style>
