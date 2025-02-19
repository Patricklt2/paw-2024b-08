<script lang="ts">
	import type { PageProps } from './$types';
	import type * as API from '$lib/types/api';

	import Pagination from '$lib/components/Pagination.svelte';
	import Article from '$lib/components/Article.svelte';
	import Toast from '$lib/components/Toast.svelte';

	import { request } from '$lib/modules/api.svelte';
	import { base } from '$app/paths';

	import * as m from '$lib/paraglide/messages';

	let { data }: PageProps = $props();
</script>

<div class="flex size-full">
	<div class="flex w-1/5"></div>
	<div class="flex w-3/5 flex-col gap-4 *:h-auto">
		<Pagination href="/api/v1/communities/{data.community.name}/articles">
			{#snippet loading()}
				{#each { length: 5 }}
					<Article preview />
				{/each}
			{/snippet}

			{#snippet children(resource)}
				{#await request<API.Article>(resource)}
					<Article preview />
				{:then article}
					<Article {article} preview />
				{:catch error}
					<Toast message={error.message} --bg-color="red" --color="black" />
				{/await}
			{/snippet}
		</Pagination>
	</div>
	<div class="flex h-fit w-1/5 flex-col items-center gap-4 px-8">
		<a
			href="{base}/create/article?community={data.community.name}"
			class="w-full cursor-pointer rounded-full bg-sky-800 px-4 py-2 text-xl font-extrabold text-white transition-colors hover:bg-sky-700"
		>
			{m.community_create_article()}
		</a>
	</div>
</div>
