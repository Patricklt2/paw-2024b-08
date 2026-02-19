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

<div class="flex h-full w-full items-center justify-center p-6">
	<div class="flex h-fit w-full max-w-4xl flex-col items-center rounded-4xl bg-white p-8 shadow-lg">
		<h1 class="mb-6 text-3xl font-bold text-slate-900">{m.create_thread_title()}</h1>

		<form {onsubmit} class="flex w-full flex-col items-center gap-6">
			
			<div class="flex w-full flex-col gap-2">
				<h3 class="ml-2 text-lg font-bold text-slate-700">{m.create_title()}</h3>
				<input
					type="text"
					bind:value={title}
					required
					name="title"
					id="title"
					placeholder={m.create_title()}
					class="w-full rounded-2xl border-2 border-gray-200 bg-gray-50 p-2 text-lg 
					transition-all focus:border-sky-600 focus:bg-white focus:outline-none"
				/>
			</div>

			<div class="flex w-full flex-col gap-2">
				<h3 class="ml-2 text-lg font-bold text-slate-700">{m.create_thread_tags()}</h3>
				<MultiSelect bind:selected {options} maxSelect={10} required placeholder="Tags" />
			</div>

			<div class="flex w-full flex-col gap-2">
				<h3 class="ml-2 text-lg font-bold text-slate-700">{m.create_thread_content()}</h3>
				<div class="h-64 w-full overflow-hidden rounded-3xl border-2 border-gray-200 
				bg-gray-50 transition-all focus-within:border-sky-600 focus-within:bg-white">
					<Markdown bind:value={body} editor />
				</div>
			</div>

			{#if form()?.error}
				<div class="w-full rounded-2xl border border-red-100 bg-red-50 p-4 text-center">
					<p class="font-medium text-red-600">
						{form()?.error.message}
					</p>
				</div>
			{/if}

			<button
				type="submit"
				class="w-fit min-w-64 cursor-pointer rounded-full bg-sky-800 px-9 py-2 text-xl 
				font-bold text-white transition-all hover:bg-sky-700 hover:shadow-md active:scale-95"
			>
				{m.create_button()}
			</button>

			<input type="hidden" name="body" id="body" value={body} />
			{#if community}
				<input type="hidden" name="community" id="community" value={community ?? ''} />
			{/if}
			{#each selected as tag (tag.value)}
				<input type="hidden" name="tags" id="tags" value={tag.value} />
			{/each}
		</form>
	</div>
</div>