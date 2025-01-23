<script lang="ts">
	// Here you import the component you want to test
	import Thread from '$lib/components/thread.svelte';

	let inputs = $state({}) as Record<string, string>;

	let variables = $derived(
		Object.fromEntries(Object.entries(inputs).map(([key, value]) => [key, eval(`(${value})`)]))
	);

	let width = $state(100);
	let height = $state(100);

	let key = $state(false);
	let hide = $state(false);

	let box: HTMLDivElement | null = $state(null);

	function add() {
		const name = prompt('Variable name');
		if (!name) return;
		inputs = { ...inputs, [name]: '0' };
	}

	function remove(name: string) {
		delete inputs[name];
	}

	function toggle_hide(e: KeyboardEvent) {
		if (e.key !== 'Escape') return;
		hide = !hide;
	}
</script>

{#snippet component()}
	{/* @ts-ignore */ null}
	<!-- You only need to change this name to the component you want to test -->
	<Thread {...variables} />
{/snippet}

{#snippet try_catch()}
	<div
		class="flex {hide
			? 'h-screen'
			: 'h-full'} w-full items-center justify-center rounded-xl bg-gray-200 {hide ? 'p-0' : 'p-16'}"
	>
		<div bind:this={box} style:width={width + '%'} style:height={height + '%'}>
			{#key key}
				<svelte:boundary>
					{@render component()}

					{#snippet failed(error, reset)}
						<div class="flex flex-col items-center justify-center gap-4">
							<p>Something went wrong:</p>
							<pre>{error}</pre>
							<button onclick={reset}>oops! try again</button>
						</div>
					{/snippet}
				</svelte:boundary>
			{/key}
		</div>
	</div>
{/snippet}

<svelte:body onkeydown={toggle_hide} />

{#if !hide}
	<div class="flex h-screen w-screen flex-col items-center justify-center p-8 pt-2">
		<div class="flex h-full max-h-40 w-full items-center justify-around gap-4">
			<div class="flex h-full w-2/3 flex-wrap items-center justify-evenly overflow-y-auto">
				{#each Object.keys(inputs) as name}
					<div class="flex w-1/4 flex-col p-1">
						<div class="flex items-center justify-between px-1.5">
							<label for={name} class="w-7/8 overflow-hidden text-ellipsis">{name}</label>
							<button onclick={() => remove(name)}>x</button>
						</div>
						<textarea
							{name}
							id={name}
							bind:value={inputs[name as keyof typeof inputs]}
							oninput={() => (key = !key)}
							class="rounded-md border-2 border-gray-200"
						></textarea>
					</div>
				{/each}
				<div class="flex h-full items-center">
					<button
						class="mt-5 flex h-14 w-14 cursor-pointer items-center justify-center rounded-lg inset-shadow-sm shadow-lg"
						onclick={add}>+</button
					>
				</div>
			</div>
			<div class="flex h-full w-1/3 min-w-12 flex-col justify-center gap-4">
				<div class="flex w-full flex-col gap-2">
					<label for="width" class="mb-2 block text-sm font-medium text-gray-900 dark:text-white">
						Width {width}% ({box?.offsetWidth}px +- 10px)
					</label>
					<input
						id="width"
						type="range"
						bind:value={width}
						class="h-2 w-full cursor-pointer appearance-none rounded-lg bg-gray-200 dark:bg-gray-700"
					/>
				</div>
				<div class="flex w-full flex-col gap-2">
					<label for="height" class="mb-2 block text-sm font-medium text-gray-900 dark:text-white">
						Height {height}% ({box?.offsetHeight}px +- 10px)
					</label>
					<input
						id="height"
						type="range"
						bind:value={height}
						class="h-2 w-full cursor-pointer appearance-none rounded-lg bg-gray-200 dark:bg-gray-700"
					/>
				</div>
			</div>
		</div>
		<div class="flex h-full w-full items-center justify-center">
			{@render try_catch()}
		</div>
	</div>
{:else}
	{@render try_catch()}
{/if}
