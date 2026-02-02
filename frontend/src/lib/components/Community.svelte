<script lang="ts">
	import type * as API from '$lib/types/api';

	import * as m from '$lib/paraglide/messages.js';
	import { ApiError, request, send } from '$lib/modules/api.svelte';
	import { base } from '$app/paths';

	interface Params {
		/** Whether to link to the community (auto-disabled while loading) */
		linked?: boolean;
		/** The community to display (undefined or null if loading) */
		community?: API.Community | null;
		/**
		 * Callback for when the user clicks the follow button
		 *
		 * @param follow True if the user wants to follow the community, false to unfollow
		 */
		onfollow?: (follow: boolean) => void;
	}

	let { community, linked = false, onfollow }: Params = $props();

	let key = $state(false);

	/**
	 * @returns null for loading
	 * @returns true for following
	 * @returns false for not following
	 */
	async function following() {
		if (!community) return null;

		try {
			await send.auth(`/api/communities/${community.name}/subscriptions`);
		} catch (error) {
			if (!(error instanceof ApiError)) throw error;
			if (error.status === 404 || error.status === 401) return false;
			throw error;
		}

		return true;
	}

	let meta = $derived(request<API.CommunityMetadata>(community?.links.meta ?? null, { type: 'community', subtype: 'meta' }));
</script>

{#if linked}
	<a href={community ? `${base}/community/${community.name}` : '#'} class="size-full">
		{@render inner()}
	</a>
{:else}
	<div class="contents size-full">
		{@render inner()}
	</div>
{/if}

{#snippet inner()}
	<div
		class="community grid size-full gap-x-2 rounded-lg bg-linear-to-b from-sky-800 from-50% to-white to-50% p-4"
	>
		<div class="row-span-2 flex size-full items-center justify-center rounded-lg bg-white p-1.5">
			{#if community}
				<img
					class="aspect-square size-full rounded-lg object-cover"
					src={community.links.image}
					alt={community.name}
				/>
			{:else}
				<div
					class="aspect-square h-full max-h-56 rounded-lg bg-gray-200 motion-safe:animate-pulse dark:bg-gray-700"
					data-testid="skeleton-loading"
				></div>
			{/if}
		</div>
		<div class="flex size-full items-end p-2">
			{#if community}
				<h3 class="truncate text-4xl font-bold text-white">
					{community.name}
				</h3>
			{:else}
				<div
					class="mb-2 h-3 w-2/3 rounded-lg bg-gray-200 motion-safe:animate-pulse dark:bg-gray-700"
				></div>
			{/if}
		</div>
		<div class="col-start-3 row-start-1 flex items-end gap-2 py-4">
			{#snippet pill(data?: string, onclick?: () => void)}
				{@const css = 'rounded-full bg-white px-2 font-bold text-nowrap text-clip'}

				{#if onclick}
					<button
						{onclick}
						class="{css} cursor-pointer transition-colors duration-300 hover:bg-slate-900 hover:text-white"
						data-testid="test-button"
					>
						{data}
					</button>
				{:else}
					<span class={css} data-testid="test-meta">
						{data}
					</span>
				{/if}
			{/snippet}

			{#each ['followers', 'threads', 'articles'] as key (key)}
				{@const type = key as 'followers' | 'threads' | 'articles'}

				{#await meta}
					{@render pill(m.loading())}
				{:then data}
					{@render pill(m[`community_chip_${type}` as const]({ count: data[type] }))}
				{:catch error}
					{@render pill(`${m.error()} ${error}`)}
				{/await}
			{/each}

			{#if onfollow}
				{#key key}
					{#await following()}
						{@render pill(m.loading())}
					{:then following}
						{#if following === null}
							{@render pill(m.loading())}
						{:else}
							{@const msg = following ? m.following() : m.follow()}
							{@render pill(msg, async () => {
								await onfollow(!following);
								key = !key;
							})}
						{/if}
					{/await}
				{/key}
			{/if}
		</div>
		<p class="col-span-2 col-start-2 row-start-2 p-2">{community?.description}</p>
	</div>
{/snippet}

<style>
	.community {
		grid-template-columns: auto minmax(40%, 1fr) auto;
		grid-template-rows: 50% 50%;
	}
</style>
