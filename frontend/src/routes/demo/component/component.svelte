<script>
	// Import here the component you want to test
	import Component from '$lib/components/Markdown.svelte';

	const variables = $props();
</script>

<Component {...variables} />
