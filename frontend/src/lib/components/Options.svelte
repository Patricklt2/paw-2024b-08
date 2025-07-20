<script lang="ts">
	import { base } from '$app/paths';
	let open: boolean = $state(true);

	interface Params {
		resource: string;
		onclick?: () => void;
	}

	let { resource, onclick }: Params = $props();
</script>

<!-- svelte-ignore a11y_click_events_have_key_events -->
<!-- svelte-ignore a11y_no_static_element_interactions -->
<div
	class="opacity-fix fixed top-0 left-0 z-50 flex h-screen w-screen items-center justify-center bg-gray-400"
	data-testid="options-menu"
	onclick={(e) => (open = e.target !== e.currentTarget)}
	aria-label="overlay"
>
	<div
		class="flex h-auto w-64 flex-col items-center justify-center gap-4 rounded-2xl bg-white py-8 opacity-none"
	>
		<a
			href="{base}/create/report/{resource}"
			class="h-fit w-3/4 cursor-pointer rounded-2xl bg-blue-700 text-white transition-colors hover:bg-blue-800 text-center "
			data-testid="options-report"
			>Crear Reporte</a
		>
		{#if onclick}
			<button
				{onclick}
				class="h-fit w-3/4 cursor-pointer rounded-2xl bg-red-700 text-white transition-colors hover:bg-red-800 text-center"
				data-testid="options-delete"
				>Borrar</button
			>
		{/if}
	</div>
</div>

<style>
	.opacity-fix {
		opacity: 0.5;
	}
</style>
