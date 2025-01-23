<script>
	import Thread from '$lib/components/thread.svelte';

	const variables = $props();
</script>

{@debug variables}

<!-- You only need to change this name to the component you want to test -->
<Thread {...variables} />
