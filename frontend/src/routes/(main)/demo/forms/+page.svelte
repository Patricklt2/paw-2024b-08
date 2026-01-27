<script lang="ts">
	import { form, onsubmit } from './form.svelte';
	// eslint-disable-next-line svelte/no-inspect
	$inspect(form());
</script>

{#if form()?.success}
	<!-- this message is ephemeral; it exists because the page was rendered in
	       response to a form submission. it will vanish if the user reloads -->
	<p>Successfully logged in!</p>
{/if}

<form {onsubmit}>
	<input type="text" name="name" placeholder="Name" required value={form()?.name ?? ''} />
	<button type="submit">Submit</button>
</form>

<form {onsubmit}>
	<input type="text" name="name" placeholder="Name" required value={form()?.name ?? ''} />
	<input type="file" name="image" id="image" accept="image/*" required />
	<button type="submit">Submit</button>
</form>
