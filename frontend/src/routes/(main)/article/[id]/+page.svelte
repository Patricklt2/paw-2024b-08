<script lang="ts">
	import type { PageProps } from './$types';

	import Article from '$lib/components/Article.svelte';

	let { data }: PageProps = $props();
	let article = $derived(data.article);
</script>

<div class="article-view mx-auto h-fit w-3/5 gap-6 py-8">
	<Article {article} />
</div>
