<script lang="ts">
	import type { PageProps } from './$types';

	import MultiSelect from 'svelte-multiselect';

	import { form, onsubmit, reset } from './form.svelte';

	import * as m from '$lib/paraglide/messages';

	let { data }: PageProps = $props();
	// Intentional non-mutable data
	// svelte-ignore state_referenced_locally
	const { tags } = data;

	let options = $derived(tags.map((tag) => ({ label: m.tags({ tag }), value: tag })));
	let selected = $state([] as typeof options);

	let image = $state(null as File | null);
</script>

<form {onsubmit} class="flex w-full flex-col items-center gap-8 px-32 py-8" oninput={reset}>
	<input
		type="text"
		name="name"
		placeholder={m.create_community_name()}
		required
		class="w-1/3 border-b text-lg"
	/>
	<MultiSelect bind:selected {options} maxSelect={10} required placeholder="Tags" />
	<label for="description" class="flex w-full flex-col items-center gap-2">
		{m.create_description()}
		<textarea name="description" required class="h-16 w-2/3 border"></textarea>
	</label>
	<label
		for="image"
		class="flex cursor-pointer items-center gap-2 rounded-full bg-sky-800 px-6 py-2 text-white"
	>
		{m.create_image()}
		{#if image}
			<svg
				xmlns="http://www.w3.org/2000/svg"
				fill="none"
				viewBox="0 0 24 24"
				stroke-width="1.5"
				stroke="currentColor"
				class="size-6 stroke-green-400"
			>
				<path
					stroke-linecap="round"
					stroke-linejoin="round"
					d="M9 12.75 11.25 15 15 9.75M21 12c0 1.268-.63 2.39-1.593 3.068a3.745 3.745 0 0 1-1.043 3.296 3.745 3.745 0 0 1-3.296 1.043A3.745 3.745 0 0 1 12 21c-1.268 0-2.39-.63-3.068-1.593a3.746 3.746 0 0 1-3.296-1.043 3.745 3.745 0 0 1-1.043-3.296A3.745 3.745 0 0 1 3 12c0-1.268.63-2.39 1.593-3.068a3.745 3.745 0 0 1 1.043-3.296 3.746 3.746 0 0 1 3.296-1.043A3.746 3.746 0 0 1 12 3c1.268 0 2.39.63 3.068 1.593a3.746 3.746 0 0 1 3.296 1.043 3.746 3.746 0 0 1 1.043 3.296A3.745 3.745 0 0 1 21 12Z"
				/>
			</svg>
		{/if}

		<input type="file" name="image" id="image" class="hidden" bind:value={image} />
	</label>
	{#if form()}
		<p class="text-red-400">
			{form()?.error.message}
		</p>
	{/if}
	<input
		type="submit"
		value={m.create_button()}
		class="w-64 cursor-pointer rounded-full bg-sky-800 px-4 py-2 font-bold text-white transition-colors hover:bg-sky-700"
	/>

	{#each selected as tag (tag.value)}
		<input type="hidden" name="tags" id="tags" value={tag.value} />
	{/each}
</form>
