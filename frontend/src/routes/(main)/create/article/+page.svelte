<script lang="ts">
	import type { PageProps } from './$types';

	import MultiSelect from 'svelte-multiselect';
	import Markdown from '$lib/components/Markdown.svelte';

	import { onsubmit } from './form.svelte';

	import * as m from '$lib/paraglide/messages';

	let { data }: PageProps = $props();
	const { tags } = data;

	let title = $state('');

	let options = $derived(tags.map((tag) => ({ label: m.tags({ tag }), value: tag })));
	let selected = $state([]);

	let body = $state('');

	const community = $derived(data.community);
</script>

<form {onsubmit} class="flex w-full flex-col items-center gap-4 px-32 py-8">
	<input type="text" bind:value={title} required name="title" placeholder="Title" />
	<MultiSelect bind:selected {options} name="tags" maxSelect={10} required placeholder="Tags" />
	<Markdown bind:value={body} editor />

	<input type="hidden" name="body" id="body" value={body} />
	<input type="hidden" name="community" id="community" value={community ?? ''} />
</form>
