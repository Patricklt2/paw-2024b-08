<script lang="ts">
	import type * as API from '$lib/types/api';

	import * as m from '$lib/paraglide/messages.js';
	import { request } from '$lib/modules/api.svelte';
	import { base } from '$app/paths';

	interface Params {
		/** Whether to link to the community (auto-disabled while loading) */
		linked: boolean;
		/** The community to display (undefined or null if loading) */
		community?: API.Community | null;
		/**
		 * Callback for when the user clicks the follow button
		 *
		 * @param follow True if the user wants to follow the community, false to unfollow
		 */
		onfollow: (follow: boolean) => void;
	}

	let { community, linked = false }: Params = $props();

	let meta = $derived(request<API.CommunityMetadata>(community?.meta ?? null));
</script>

{#if linked}
	<a href={community ? `${base}/community/${community.name}` : '#'} class="h-full w-full">
		{@render inner()}
	</a>
{:else}
	<div class="contents h-full w-full">
		{@render inner()}
	</div>
{/if}

{#snippet inner()}
	<div
		class="community grid h-full w-full gap-x-2 rounded-lg bg-gradient-to-b from-sky-800 from-50% to-white to-50% p-4"
	>
		<div class="row-span-2 flex size-full items-center justify-center rounded-lg bg-white p-1.5">
			<img
				class="aspect-square size-full rounded-lg object-cover"
				src={community?.image}
				alt={community?.name}
			/>
		</div>
		<div class="flex size-full items-end p-2">
			<h3 class="truncate text-4xl font-bold text-white">
				{community?.name}
			</h3>
		</div>
		<div class="col-start-3 row-start-1 flex items-end gap-2 py-4">
			{#each ['followers', 'threads', 'articles'] as key}
				{@const type = key as 'followers' | 'threads' | 'articles'}

				{#snippet pill(data?: string)}
					<span class="rounded-full bg-white px-2 font-bold text-nowrap text-clip">
						{data}
					</span>
				{/snippet}

				<!-- TODO: Traducir -->
				{#await meta}
					{@render pill(m.loading())}
				{:then data}
					{@render pill(m[`community_chip_${type}` as const]({ count: data[type] }))}
				{:catch error}
					{@render pill(`${m.error()} ${error}`)}
				{/await}
			{/each}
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
