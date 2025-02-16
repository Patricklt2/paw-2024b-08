<script lang="ts">
	import { renderKeyOnLanguage } from '$lib/modules/i18n.svelte';
	import * as m from '$lib/paraglide/messages.js';
	import '../app.css';
	let { children } = $props();
</script>

{#key renderKeyOnLanguage()}
	<div class="web grid min-h-screen w-full gap-4">
		<nav></nav>
		<main>
			{@render children()}
		</main>
		<footer class="w-full border-t bg-neutral-100 py-6 text-center">
			{@render footer()}
		</footer>
	</div>
{/key}

{#snippet footer()}
	<p>&copy; 2025 ITBA Exchange. {m.copyright()}.</p>
{/snippet}

<style>
	.web {
		grid-template-columns: 1fr;
		grid-template-rows: auto 1fr auto;
	}
</style>
