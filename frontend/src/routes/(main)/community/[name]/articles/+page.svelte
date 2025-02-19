<script lang="ts">
	import type { PageProps } from './$types';
	import type * as API from '$lib/types/api';

	import Pagination from '$lib/components/Pagination.svelte';
	import Article from '$lib/components/Article.svelte';
	import Toast from '$lib/components/Toast.svelte';

	import { request } from '$lib/modules/api.svelte';

	let { data }: PageProps = $props();
</script>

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
