<script lang="ts">
	import type { PageProps } from './$types';
	import CreateComponent from '$lib/components/CreateComponent.svelte';
	import { form, onsubmit } from './form.svelte';
	import { m } from '$lib/paraglide/messages';

	let { data }: PageProps = $props();
</script>

<CreateComponent
	heading={m.create_thread_title()}
	tags={data.tags}
	community={data.community}
	formState={form}
	{onsubmit}
/>