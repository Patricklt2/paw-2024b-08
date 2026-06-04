<script lang="ts">
	import { scale } from 'svelte/transition';

	interface Params {
		/** The message to display in the toast */
		message: string;
	}

	let { message }: Params = $props();

	let open = $state(true);
	let toast: HTMLDialogElement | null = $state(null);

	function onclick() {
		toast?.close();
		open = false;
	}
</script>

{#if open}
	<dialog
		open
		transition:scale
		bind:this={toast}
		class="fixed bottom-[2%] left-[99%] z-50 flex w-[30vw] -translate-x-full justify-between gap-4 rounded-2xl
            border-0 bg-(--bg-color) p-4 text-(--color) shadow-2xl border border-transparent 
			dark:border-white/20 dark:shadow-black/50"
		data-testid="toast-test"
	>
		<p>{message}</p>
		<form method="dialog">
			<button
				{onclick}
				class="absolute top-2.5 right-2.5 cursor-pointer border-none bg-none text-2xl
                    text-(--color) opacity-100 transition-opacity hover:opacity-80 dark:hover:opacity-70"
			>
				&times;
			</button>
		</form>
	</dialog>
{/if}
