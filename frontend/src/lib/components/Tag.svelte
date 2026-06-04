<script lang="ts">
	import type { HTMLAnchorAttributes } from 'svelte/elements';
	import type { TagsInputs } from '$lib/paraglide/messages.js';

	import { base } from '$app/paths';

	import * as m from '$lib/paraglide/messages.js';

	interface Params extends HTMLAnchorAttributes {
		/**
		 * The tag to show, undefined for loading skeleton.
		 */
		tag?: string;
	}

	let props: Params = $props();
</script>

<a
	href={props.tag ? `${base}/search?filter=${props.tag}` : '#'}
	{...props}
	class="rounded-xl border bg-sky-200 px-2.5 py-1 text-sm font-semibold text-blue-800 transition-colors duration-300 ease-in-out hover:border-sky-900 hover:bg-cyan-600 hover:text-white
	dark:border-slate-600 dark:bg-slate-700 dark:text-sky-300 dark:hover:border-sky-400 dark:hover:bg-sky-600 dark:hover:text-white"
	data-testid="tag"
>
	{#if props.tag}
		#{m.tags({ tag: props.tag as TagsInputs['tag'] }) ?? props.tag}
	{:else}
		<p class="motion-safe:animate-bounce">...</p>
	{/if}
</a>
