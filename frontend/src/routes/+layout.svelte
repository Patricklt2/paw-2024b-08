<script lang="ts">
	import { renderKeyOnLanguage } from '$lib/modules/i18n.svelte';

	import '../app.css';

	let { children } = $props();
</script>

{#key renderKeyOnLanguage()}
	{@render children()}
{/key}
