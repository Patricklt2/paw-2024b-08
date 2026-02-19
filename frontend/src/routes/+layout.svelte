<script lang="ts">
	import { renderKeyOnLanguage } from '$lib/modules/i18n.svelte';

	import '../app.css';
	import { afterNavigate } from '$app/navigation';

	afterNavigate(({ type }) => {
		if (type === 'popstate') {
			window.scrollTo(0, 0);
		}
	});

	let { children } = $props();
</script>

{#key renderKeyOnLanguage()}
	{@render children()}
{/key}
