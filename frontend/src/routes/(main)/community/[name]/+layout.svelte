<script lang="ts">
	import type { LayoutProps } from './$types';

	import Community from '$lib/components/Community.svelte';
	import Toast from '$lib/components/Toast.svelte';

	import { ApiError, del, put } from '$lib/modules/api.svelte';
	import { page } from '$app/state';
	import { goto } from '$app/navigation';
	import { base } from '$app/paths';

	import * as m from '$lib/paraglide/messages';

	let { data, children }: LayoutProps = $props();

	let error: string | null = $state(null);
	async function onfollow(s: boolean) {
		try {
			if (s) {
				await put(`/api/v1/communities/${data.community.name}/subscriptions`);
			} else {
				await del(`/api/v1/communities/${data.community.name}/subscriptions`);
			}
		} catch (e) {
			if (e instanceof ApiError && e.status === 401) {
				await goto(`${base}/login`);
			}

			error = m.error();
		}
	}
</script>

<div class="flex h-full py-16">
	<div class="community-page grid size-full justify-items-center gap-8">
		<div class="h-full w-4/5">
			<Community community={data.community} {onfollow} />
		</div>
		<div class="flex gap-4">
			{#snippet button(href: string, text: string, selected: boolean)}
				<a
					{href}
					class="rounded-full px-4 py-2 font-bold text-white hover:bg-sky-600 {selected
						? 'bg-sky-600'
						: 'bg-sky-800'}"
				>
					{text}
				</a>
			{/snippet}

			{@render button('./threads', m.community_threads(), page.url.pathname.endsWith('/threads'))}
			{@render button(
				'./articles',
				m.community_articles(),
				page.url.pathname.endsWith('/articles')
			)}
		</div>
		<div class="flex w-3/5 flex-col gap-4 *:h-auto">
			{@render children()}
		</div>
	</div>
</div>

{#if error}
	<Toast message={error} />
{/if}

<style>
	.community-page {
		grid-template-rows: 10rem auto 1fr;
		grid-template-columns: 100%;
	}
</style>
