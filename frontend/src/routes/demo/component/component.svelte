<script>
	// Import here the component you want to test
	import Thread from '$lib/components/thread.svelte';

	const variables = $props();
</script>

<!-- You only need to change the component name to the one you want to test -->
<Thread {...variables} />
