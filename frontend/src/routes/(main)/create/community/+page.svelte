<script lang="ts">
	import type { PageProps } from './$types';
	import CreateComponent from '$lib/components/CreateComponent.svelte';
	import { form, onsubmit, reset } from './form.svelte.ts';
	import * as m from '$lib/paraglide/messages';

	let { data }: PageProps = $props();
</script>

<CreateComponent
	heading={m.create_community_title()}
	showTitle={true}
	titleLabel={m.create_community_name()}
	titleName="name"
	showTags={true}
	tagsData={data.tags.map((t) => t.tag)}
	showDescription={true}
	showImage={true}
	formState={form}
	{onsubmit}
	oninput={reset}
/>
