<script lang="ts">
	import type { HTMLAnchorAttributes } from 'svelte/elements';

	import * as m from '$lib/paraglide/messages.js';
	import { base } from '$app/paths';

	interface Params extends HTMLAnchorAttributes {
		tag: string;
	}

	let props: Params = $props();
</script>

<a
	href="{base}/search?tag={props.tag}"
	{...props}
	class="rounded-xl border bg-sky-200 px-2.5 py-1 text-sm font-semibold text-blue-800 transition-colors duration-300 ease-in-out hover:border-sky-900 hover:bg-cyan-600 hover:text-white"
>
	#{m[props.tag as keyof typeof m] ?? props.tag}
</a>
