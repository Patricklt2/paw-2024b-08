<script lang="ts">
	import { resolve } from '$app/paths';
	import { fade, scale } from 'svelte/transition';
	import * as m from '$lib/paraglide/messages.js';

	interface Props {
		resource: string;
		onclose: () => void;
		ondelete?: () => void;
		onclosethread?: () => void;
	}

	let { resource, onclose, ondelete, onclosethread }: Props = $props();

	function handleKeydown(e: KeyboardEvent) {
		if (e.key === 'Escape') {
			e.stopPropagation();
			onclose();
		}
	}
</script>

<svelte:window onkeydown={handleKeydown} />

<div
	class="fixed inset-0 z-100 flex h-screen w-screen
		items-center justify-center bg-gray-900/20 backdrop-blur-sm dark:bg-gray-900/60"
	data-testid="options-menu"
	role="button"
	tabindex="0"
	onclick={(e) => {
		if (e.target === e.currentTarget) {
			onclose();
		}
	}}
	onkeydown={(e) => {
		if (e.key === 'Enter' || e.key === ' ') onclose();
	}}
	transition:fade={{ duration: 150 }}
>
	<div
		class="flex w-72 flex-col gap-3 rounded-2xl bg-white p-6 shadow-2xl ring-1 ring-black/5
		dark:bg-slate-800 dark:ring-white/10"
		role="dialog"
		aria-modal="true"
		transition:scale={{ start: 0.95, duration: 150 }}
	>
		<h3 class="text-center text-lg font-bold text-gray-800 dark:text-gray-300">
			{m.options_title() ?? 'Options'}
		</h3>

		<a
			href={resolve('/(main)/create/report/[type]', { type: resource })}
			class="flex w-full items-center justify-center gap-2 rounded-xl
				bg-sky-800 px-4 py-2.5 font-semibold text-white shadow-sm transition-all
				hover:bg-sky-700 hover:shadow-md active:scale-95 dark:text-gray-300"
			data-testid="options-report"
			onclick={onclose}
		>
			{m.options_report() ?? 'Report'}
		</a>

		{#if ondelete}
			<button
				onclick={() => {
					ondelete();
					onclose();
				}}
				class="flex w-full cursor-pointer items-center justify-center gap-2 rounded-xl bg-sky-800
					px-4 py-2.5 font-semibold text-white shadow-sm transition-all
					hover:bg-sky-700 hover:shadow-md active:scale-95 dark:text-gray-300"
				data-testid="options-delete"
			>
				{m.options_delete() ?? 'Delete'}
			</button>
		{/if}

		{#if onclosethread}
			<button
				onclick={() => {
					onclosethread();
					onclose();
				}}
				class="flex w-full cursor-pointer items-center justify-center gap-2 rounded-xl bg-sky-800
					px-4 py-2.5 font-semibold text-white shadow-sm transition-all
					hover:bg-sky-700 hover:shadow-md active:scale-95"
				data-testid="options-close-thread"
			>
				{m.options_close_thread() ?? 'Close Thread'}
			</button>
		{/if}

		<button
			class="mt-2 w-full cursor-pointer rounded-lg py-2 text-sm font-medium
				text-gray-500 hover:bg-gray-100 hover:text-gray-700
				dark:text-gray-400 dark:hover:bg-slate-700 dark:hover:text-gray-200"
			onclick={onclose}
		>
			{m.options_cancel() ?? 'Cancel'}
		</button>
	</div>
</div>
