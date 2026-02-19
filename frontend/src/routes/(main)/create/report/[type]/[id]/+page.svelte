<script lang="ts">
	import type { PageData } from './$types';
	import CreateComponent from '$lib/components/CreateComponent.svelte';
	import { form, onsubmit } from './form.svelte';
	import * as m from '$lib/paraglide/messages';

	let { data }: { data: PageData } = $props();
</script>

<CreateComponent
	heading={m.report_title()}
	showDescription={true}
	descriptionLabel={m.report_label()}
	descriptionName="body" 
	formState={form}
	{onsubmit}
>
	<input type="hidden" name="type" value={data.params.type} />
	<input type="hidden" name="id" value={data.params.id} />
</CreateComponent>
