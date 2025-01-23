<script lang="ts">
	import type * as API from '$lib/types/api';

	interface PageProps {
		thread: API.Thread;
		metadata: API.ThreadMetadata;
	}

	let { thread, metadata }: PageProps = $props();
</script>

<div data-thread class="flex h-full w-full flex-row rounded-md bg-white p-4 shadow-md">
	<div class="ml-4 flex-grow">Hello {thread.title}!</div>
	<div class="min-h-8 w-16 rounded-full"></div>
</div>
