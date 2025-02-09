<script lang="ts">
	import type { PageProps } from './$types';

	import { enhance } from '$app/forms';

	let { data, form }: PageProps = $props();
</script>

<form method="post" class="m-8" autocomplete="off" use:enhance>
	<label for="secret">
		Type a 10s secret:
		<input name="secret" class="rounded border" value={data?.secret ?? ''} />
	</label>

	{#if form?.success}
		<p>Updated secret!</p>
	{/if}
</form>
