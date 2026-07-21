<script lang="ts">
	import type { PageProps } from './$types';
	import CreateComponent from '$lib/components/CreateComponent.svelte';
	import { form, onsubmit } from './form.svelte.ts';
	import { m } from '$lib/paraglide/messages.js';

	let { data }: PageProps = $props();
</script>

<CreateComponent
	heading={m.create_thread_title()}
	showTitle={true}
	showTags={true}
	tagsData={data.tags.map((t) => t.tag)}
	showMarkdown={true}
	formState={form}
	{onsubmit}
>
	{#if data.community}
		<input type="hidden" name="community" id="community" value={data.community} />
	{/if}
</CreateComponent>
