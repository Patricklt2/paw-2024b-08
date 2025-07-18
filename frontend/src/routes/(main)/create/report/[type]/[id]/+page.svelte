<script lang="ts">
	import { goto } from '$app/navigation';
	import { base } from '$app/paths';
	import { create } from '$lib/modules/api.svelte';
	import type { PageData } from './$types';
	import * as m from '$lib/paraglide/messages';

	async function onsubmit(form: any) {
		form.preventDefault();

		try {
			// @ts-expect-error idc
			await create('reports/' + data.params.type, new FormData(form.target));
			await goto(base);
		} catch (e) {
			console.error(e);
		}
	}

	let { data }: { data: PageData } = $props();
</script>

<form {onsubmit} class="flex w-full flex-col items-center gap-4 px-32 py-8">
	<div class="h-96 w-full">
		<input type="text" name="body" placeholder="Report" />
	</div>
	<input
		type="submit"
		value={m.create_button()}
		class="w-64 cursor-pointer rounded-full bg-sky-800 px-4 py-2 text-white transition-colors hover:bg-sky-700"
	/>

	<input type="hidden" name="id" id="id" value={data.params.id} />
</form>
