<script lang="ts">
	import { renderKeyOnLanguage } from '$lib/modules/i18n.svelte';
	import favicon from '$assets/favicon.png';

	import '../app.css';
	import { afterNavigate } from '$app/navigation';

	afterNavigate(({ type }) => {
		if (type === 'popstate') {
			window.scrollTo(0, 0);
		}
	});

	let { children } = $props();
</script>

<svelte:head><link rel="icon" href={favicon} /></svelte:head>

{#key renderKeyOnLanguage()}
	{@render children()}
{/key}

<style>
	:global(html) {
		color-scheme: light dark;
	}

	:global(body) {
		background-color: #f5f5f5;
		margin: 0;
	}

	@media (prefers-color-scheme: dark) {
		:global(body) {
			background-color: #0f172a;
		}
	}
</style>
