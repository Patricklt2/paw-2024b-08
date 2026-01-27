<script lang="ts">
	import type { PageProps } from './$types';

	import MultiSelect from 'svelte-multiselect';
	import Markdown from '$lib/components/Markdown.svelte';

	import { form, onsubmit } from './form.svelte';

	import * as m from '$lib/paraglide/messages';

	let { data }: PageProps = $props();
	// Intentional non-mutable data
	// svelte-ignore state_referenced_locally
	const { tags } = data;

	let title = $state('');

	let options = $derived(tags.map((tag) => ({ label: m.tags({ tag }), value: tag })));
	let selected = $state([] as typeof options);

	let body = $state('');

	const community = $derived(data.community);
</script>

<form {onsubmit} class="flex w-full flex-col items-center gap-4 px-32 py-8">
	<input
		type="text"
		bind:value={title}
		required
		name="title"
		placeholder={m.create_title()}
		class="w-1/3 border-b text-lg"
	/>
	<MultiSelect bind:selected {options} name="tags" maxSelect={10} required placeholder="Tags" />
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
	{#if community}
		<input type="hidden" name="community" id="community" value={community} />
	{/if}
	{#each selected as tag (tag.value)}
		<input type="hidden" name="tags" id="tags" value={tag.value} />
	{/each}
</form>
