<script lang="ts">
	import type { LayoutProps } from './$types';

	import Community from '$lib/components/Community.svelte';

	import { page } from '$app/state';

	import * as m from '$lib/paraglide/messages';

	let { data, children }: LayoutProps = $props();
</script>

<div class="flex h-full py-16">
	<div class="community-page grid size-full justify-items-center gap-8">
		<div class="h-full w-4/5">
			<Community community={data.community} />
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

<style>
	.community-page {
		grid-template-rows: 10rem auto 1fr;
		grid-template-columns: 100%;
	}
</style>
