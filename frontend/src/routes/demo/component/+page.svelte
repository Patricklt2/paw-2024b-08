<script lang="ts">
	// Here you import the component you want to test
	import Thread from '$lib/components/thread.svelte';
	import Component from './component.svelte';

	let inputs = $state({}) as Record<string, string>;

	let variables = $derived(
		Object.fromEntries(Object.entries(inputs).map(([key, value]) => [key, eval(`(${value})`)]))
	);

	let width = $state(80);
	let height = $state(60);

	let key = $state(false);
	let hide = $state(false);
	let min = $state(false);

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

{#snippet try_catch()}
	<div
		class:h-screen={hide}
		class:h-full={!hide}
		class:p-16={!hide}
		class="flex w-full items-center justify-center rounded-xl bg-gray-200"
	>
		<div
			bind:this={box}
			style:width={width + 'vw'}
			style:height={!min ? height + 'vh' : ''}
			style:min-height={min ? height + 'vh' : ''}
		>
			{#key key}
				<svelte:boundary>
					<Component {...variables} />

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
	<div class="flex min-h-screen w-screen flex-col items-center justify-start gap-4 p-8 py-2">
		<div class="flex h-32 w-full items-center justify-around gap-4">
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
			<div
				class="flex h-full w-1/3 min-w-12 flex-col justify-center gap-4"
				title="% of screen width"
			>
				<div class="flex w-full flex-col gap-2">
					<label for="width" class="mb-2 block text-sm font-medium text-gray-900 dark:text-white">
						Width {width}vw ({box?.offsetWidth}px +- 10px)
					</label>
					<input
						id="width"
						type="range"
						bind:value={width}
						class="h-2 w-full cursor-pointer appearance-none rounded-lg bg-gray-200 dark:bg-gray-700"
					/>
				</div>
				<div class="flex w-full flex-col gap-2" title="% of screen height">
					<div class="mb-2 flex items-center gap-2">
						<input type="checkbox" bind:checked={min} title="Min" />
						<label for="height" class="block text-sm font-medium text-gray-900 dark:text-white">
							{min ? 'Min' : ''} Height {height}vh ({box?.offsetHeight}px +- 10px)
						</label>
					</div>
					<input
						id="height"
						type="range"
						max={200}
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
