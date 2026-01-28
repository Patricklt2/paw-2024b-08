<script lang="ts">
	import { base } from '$app/paths';
	import { fade, scale } from 'svelte/transition';
	import * as m from '$lib/paraglide/messages.js';

	interface Props {
		resource: string;
		close: () => void;
		onDelete?: () => void;
	}

	let { resource, close, onDelete }: Props = $props();

	function handleKeydown(e: KeyboardEvent) {
		if (e.key === 'Escape') {
			e.stopPropagation();
			close();
		}
	}
</script>

<svelte:window onkeydown={handleKeydown} />

<div
	class="fixed inset-0 z-100 flex h-screen w-screen
		items-center justify-center bg-gray-900/20 backdrop-blur-sm"
	role="button"
	tabindex="0"
	onclick={(e) => {
		if (e.target === e.currentTarget) {
			close();
		}
	}}
	onkeydown={(e) => {
		if (e.key === 'Enter' || e.key === ' ') close();
	}}
	transition:fade={{ duration: 150 }}
>
	<div
		class="flex w-72 flex-col gap-3 rounded-2xl bg-white p-6 shadow-2xl ring-1 ring-black/5"
		role="dialog"
		aria-modal="true"
		transition:scale={{ start: 0.95, duration: 150 }}
	>
		<h3 class="text-center text-lg font-bold text-gray-800">
			{m.options_title() ?? 'Options'}
		</h3>

		<a
			href="{base}/create/report/{resource}"
			class="flex w-full items-center justify-center gap-2 rounded-xl
				bg-sky-800 px-4 py-2.5 font-semibold text-white shadow-sm transition-all
				hover:bg-sky-700 hover:shadow-md active:scale-95"
			onclick={close}
		>
			{m.options_report() ?? 'Report'}
		</a>

		{#if onDelete}
			<button
				onclick={() => {
					onDelete();
					close();
				}}
				class="flex w-full items-center justify-center gap-2 rounded-xl bg-sky-800 px-4
					py-2.5 font-semibold text-white shadow-sm transition-all hover:bg-sky-700
					hover:shadow-md active:scale-95 cursor-pointer"
			>
				{m.options_delete() ?? 'Delete'}
			</button>
		{/if}

		<button
			class="mt-2 w-full rounded-lg py-2 text-sm font-medium text-gray-500
				hover:bg-gray-100 hover:text-gray-700 cursor-pointer"
			onclick={close}
		>
			{m.options_cancel() ?? 'Cancel'}
		</button>
	</div>
</div>
