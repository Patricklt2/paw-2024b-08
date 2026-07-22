<script lang="ts">
	import type { PageProps } from './$types';
	import CreateComponent from '$lib/components/CreateComponent.svelte';
	import { form, onsubmit } from './form.svelte.ts';
	import { m } from '$lib/paraglide/messages.js';

	let { data }: PageProps = $props();
</script>

<CreateComponent
	heading={m.create_answer_title()}
	showMarkdown={true}
	markdownLabel={m.create_answer_content()}
	formState={form}
	{onsubmit}
>
	<input type="hidden" name="type" id="type" value={data.thread ? 'thread' : 'answer'} />
	<input type="hidden" name="id" id="id" value={data.thread ?? data.answer} />
</CreateComponent>
