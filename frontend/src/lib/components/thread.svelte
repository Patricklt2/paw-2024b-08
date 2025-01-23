<script lang="ts">
	import { base } from '$app/paths';
	import type * as API from '$lib/types/api';

	interface PageProps {
		thread: API.Thread;
	}

	let { thread }: PageProps = $props();

	let user: API.User = $derived(fetch(`${base}/${thread.user}`).then((res) => res.json()));
	let meta: API.ThreadMetadata = $derived(
		fetch(`${base}/${thread.user}`).then((res) => res.json())
	);
</script>

<div data-thread class="flex h-full w-full flex-row rounded-md bg-white p-4 shadow-md">
	<div class="ml-4 flex-grow">Hello {thread.title}!</div>
	<div class="min-h-8 w-16 rounded-full"></div>
</div>
