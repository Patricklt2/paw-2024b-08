<script lang="ts">
	import type { PageProps } from './$types';

	import Markdown from '$lib/components/Markdown.svelte';

	import { onsubmit } from './form.svelte';

	// import * as m from '$lib/paraglide/messages';

	let { data }: PageProps = $props();

	let body = $state('');

	const thread = $derived(data.thread);
	const answer = $derived(data.answer);
</script>

<form {onsubmit} class="flex w-full flex-col items-center gap-4 px-32 py-8">
	<Markdown bind:value={body} editor />

	<input type="hidden" name="body" id="body" value={body} />
	<input type="hidden" name="thread" id="thread" value={thread ?? ''} />
	<input type="hidden" name="answer" id="answer" value={answer ?? ''} />
</form>
