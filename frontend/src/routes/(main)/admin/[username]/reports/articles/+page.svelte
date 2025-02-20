<script lang="ts">
	import ReportsCarrousel from '$lib/components/ReportsCarrousel.svelte';
	
	import { page } from '$app/state';
	let username = page.params.username;

	//The contentType should then be updated to /[username]/threads once end point exists
</script>

<div class="mb-3 flex h-full w-full flex-col gap-y-2 pl-6">
	<ReportsCarrousel contentType="articles" />
</div>
