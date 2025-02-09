<script lang="ts">
	import type { PageProps } from './$types';

	import { enhance } from '$app/forms';

	let { data, form }: PageProps = $props();
</script>

{#if form?.success}
	<!-- this message is ephemeral; it exists because the page was rendered in
	       response to a form submission. it will vanish if the user reloads -->
	<p>Successfully logged in! Welcome back, {data.user}</p>
{/if}

<form method="post" use:enhance enctype="multipart/form-data">
	<input type="text" name="name" placeholder="Name" required value={form?.name ?? ''} />
	<button type="submit">Submit</button>
</form>

<form method="post" use:enhance enctype="multipart/form-data">
	<input type="text" name="name" placeholder="Name" required value={form?.name ?? ''} />
	<input type="file" name="image" id="image" accept="image/*" required />
	<button type="submit">Submit</button>
</form>
