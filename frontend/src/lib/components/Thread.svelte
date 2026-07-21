<script lang="ts">
	import type * as API from '$lib/types/api';

	import Tag from './Tag.svelte';
	import UserBox from './UserBox.svelte';
	import Markdown from './Markdown.svelte';
	import Options from './Options.svelte';

	import * as m from '$lib/paraglide/messages.js';
	import { del, request, patch } from '$lib/modules/api.svelte';
	import { base } from '$app/paths';
	import { goto } from '$app/navigation';
	import { version } from '$app/environment';
	import { page } from '$app/state';

	interface Params {
		/** Whether to show a preview of the thread (shorter body and linked) */
		preview?: boolean;
		/** The thread to display (undefined or null if loading) */
		thread?: API.Thread | null;
		/** Shared optimistic state for thread closure */
		optimisticClosed?: boolean | null;
	}

	let { thread, preview = false, optimisticClosed = $bindable(null) }: Params = $props();

	let tags = $derived(
		thread?.links.tags.map(tl => request<API.Tag>(tl, { type: 'tag' })) ?? null
	);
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


	let currentUser = $derived(page.data.user as API.User | undefined);
	let canClose = $derived(thread?.links.user === currentUser?.links.self || currentUser?.admin === true);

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

	async function closeThread() {
        if (!thread) return;

        const currentMeta = await meta;
        const currentStatus = optimisticClosed ?? currentMeta.closed;
        const newStatus = !currentStatus;

        optimisticClosed = newStatus;

        try {
            const payload = new FormData();
            payload.append('closed', String(newStatus));
            await patch(thread.links.self, payload);
            
        } catch (e) {
            console.error("Failed to toggle thread status:", e);
            optimisticClosed = currentStatus;
        }
    }
</script>

{#if showOptions}
	{#await meta then data}
        {@const isClosed = optimisticClosed ?? data.closed}
        <Options
            resource="threads/{thread?.id}"
            ondelete={remove}
            onclose={() => (showOptions = false)}
            onclosethread={canClose && !isClosed? closeThread : undefined}
        />
    {/await}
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
	<article class="thread grid size-full gap-y-2 rounded-2xl bg-white p-4 shadow-lg dark:bg-slate-800 dark:text-gray-200">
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
				<h3 class="overflow-hidden pt-2 text-2xl font-bold wrap-break-word text-sky-800 dark:text-sky-300">
					{thread.title}
				</h3>
				{#await comm then community}
					{#if community}
						<a  href="{base}/community/{community.name}"  class="mb-1 flex items-center text-sm size-5 font-semibold text-slate-500 dark:text-slate-400">
							<span
								class="transition-colors hover:text-sky-600 hover:underline dark:hover:text-sky-400"
							>
								{m.community_in_thread_prefix()}{community.name}
							</span>
						</a>
					{/if}
				{/await}
			{/if}
		</div>
		<div class="flex col-start-3 items-start justify-end gap-1 self-start">
			{#await meta then data}
				{@const isClosed = optimisticClosed ?? data.closed}
				{#if isClosed }
					<svg
						xmlns="http://www.w3.org/2000/svg"
						viewBox="0 0 20 20"
						fill="currentColor"
						class="size-5 fill-gray-600 mt-2 dark:fill-gray-400"
						data-testid="closed-test"
					>
						<path
							fill-rule="evenodd"
							d="M10 1a4.5 4.5 0 0 0-4.5 4.5V9H5a2 2 0 0 0-2 2v6a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-6a2 2 0 0 0-2-2h-.5V5.5A4.5 4.5 0 0 0 10 1Zm3 8V5.5a3 3 0 1 0-6 0V9h6Z"
							clip-rule="evenodd"
						/>
					</svg>
				{/if}
			{/await}
			<!-- svelte-ignore a11y_no_static_element_interactions -->
			<!-- svelte-ignore a11y_click_events_have_key_events -->
			<svg
				xmlns="http://www.w3.org/2000/svg"
				fill="none"
				viewBox="0 0 24 24"
				stroke-width="1.5"
				stroke="currentColor"
				class="size-7 cursor-pointer mt-1 rounded-full transition-colors hover:bg-slate-300 dark:hover:bg-gray-700"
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
						<div class="pointer-events-none absolute bottom-0 left-0 h-24 w-full">
							<div class="absolute inset-0 z-10 bg-gradient-to-t from-white/90 to-transparent dark:from-slate-800/90"></div>
							
							<div class="absolute inset-0 backdrop-blur-[1px] [mask-image:linear-gradient(to_bottom,transparent_0%,black_30%)] [-webkit-mask-image:linear-gradient(to_bottom,transparent_0%,black_30%)]"></div>
							
							<div class="absolute inset-0 backdrop-blur-[2px] [mask-image:linear-gradient(to_bottom,transparent_30%,black_60%)] [-webkit-mask-image:linear-gradient(to_bottom,transparent_30%,black_60%)]"></div>
							
							<div class="absolute inset-0 backdrop-blur-[4px] [mask-image:linear-gradient(to_bottom,transparent_60%,black_100%)] [-webkit-mask-image:linear-gradient(to_bottom,transparent_60%,black_100%)]"></div>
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
					<img
						src="{base}/cached/ticks/{thread.links.correct ? 'solved' : 'pending'}.png?v={version}"
						alt={thread.links.correct ? 'Solved' : 'Pending'}
						class="size-8 {thread.links.correct ? '' : 'dark:brightness-0 dark:invert dark:opacity-60'}"
					/>
					{#await meta then data}
						<div class="flex items-center gap-1.5 mr-2 text-sky-900 dark:text-sky-300" title="Responses">
							<svg 
								xmlns="http://www.w3.org/2000/svg" 
								fill="none" 
								viewBox="0 0 24 24" 
								stroke-width="1.5" 
								stroke="currentColor" 
								class="size-7"
							>
								<path 
									stroke-linecap="round" 
									stroke-linejoin="round" 
									d="M12 20.25c4.97 0 9-3.694 9-8.25s-4.03-8.25-9-8.25S3 7.444 3 12c0 2.104.859 4.023 2.273 5.48.432.447.74 1.04.586 1.641a4.483 4.483 0 0 1-.923 1.785A5.969 5.969 0 0 0 6 21c1.282 0 2.47-.402 3.445-1.087.81.22 1.668.337 2.555.337Z" 
								/>
							</svg>
							<span class="font-bold text-md/none">{data.answers}</span>
						</div>
					{/await}
					{#each tags as tp (tp)}
						{#await tp}
							<Tag />
						{:then tag}
							<Tag {tag} />
						{/await}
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
						<UserBox {user} {subtitle} />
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
		grid-template-columns: 1fr auto minmax(3rem, auto);
        grid-template-rows: auto var(--body-size) 3.5rem;
	}
</style>
