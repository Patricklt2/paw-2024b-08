<script lang="ts">
	import type { PageData } from './$types';

	import { form, onsubmit } from './form.svelte';

	import * as m from '$lib/paraglide/messages';

	let { data }: { data: PageData } = $props();
</script>

<div class="flex h-full w-full items-center justify-center p-6">
	<div class="flex h-fit w-full max-w-2xl flex-col items-center rounded-4xl bg-white p-8 shadow-lg">
		<h1 class="mb-6 text-3xl font-bold text-slate-900">{m.report_title?.() ?? 'Create Report'}</h1>

		<form {onsubmit} class="flex w-full flex-col items-center gap-6">
			<input type="hidden" name="type" value={data.params.type} />
			<input type="hidden" name="id" value={data.params.id} />

			<div class="flex w-full flex-col gap-2">
				<label for="body" class="ml-2 text-lg font-bold text-slate-700">
					{m.report_label?.() ?? 'Description'}
				</label>
				<textarea
						id="body"
						name="body"
						placeholder={m.report_placeholder?.() ?? "Describe the issue..."}
						required
						class="h-64 w-full resize-none rounded-3xl border-2 border-gray-200 bg-gray-50
						p-6 text-lg transition-all focus:border-sky-600 focus:bg-white focus:outline-none"
				></textarea>
			</div>

			{#if form()?.error}
				<div class="w-full rounded-2xl bg-red-50 p-4 text-center border border-red-100">
					<p class="font-medium text-red-600">
						{form()?.error.message}
					</p>
				</div>
			{/if}

			<button
					type="submit"
					class="w-fit min-w-64 cursor-pointer rounded-full bg-sky-800 px-10 py-3 text-xl
					font-bold text-white transition-all hover:bg-sky-700 hover:shadow-md active:scale-95"
			>
				{m.create_button()}
			</button>
		</form>
	</div>
</div>
