<script lang="ts">
	import type { PageProps } from './$types';

	import Markdown from '$lib/components/Markdown.svelte';

	import { form, onsubmit } from './form.svelte';

	import * as m from '$lib/paraglide/messages';

	let { data }: PageProps = $props();

	let body = $state('');

	const thread = $derived(data.thread);
	const answer = $derived(data.answer);
</script>

<form {onsubmit} class="flex w-full flex-col items-center gap-4 px-32 py-8">
	<div class="h-96 w-full">
		<Markdown bind:value={body} editor />
	</div>
	{#if form()}
		<p class="text-red-400">
			{form()?.error.message}
		</p>
	{/if}
	<input
		type="submit"
		value={m.create_button()}
		class="w-64 cursor-pointer rounded-full bg-sky-800 px-4 py-2 text-white transition-colors hover:bg-sky-700"
	/>

	<input type="hidden" name="body" id="body" value={body} />
	{#if thread}
		<input type="hidden" name="thread" id="thread" value={thread} />
	{/if}
	{#if answer}
		<input type="hidden" name="answer" id="answer" value={answer} />
	{/if}
</form>
