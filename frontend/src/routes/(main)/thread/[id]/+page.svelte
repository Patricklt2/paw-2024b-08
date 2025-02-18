<script lang="ts">
	import type { PageProps } from './$types';
	import type * as API from '$lib/types/api';
	import type { HTMLButtonAttributes } from 'svelte/elements';

	import Thread from '$lib/components/Thread.svelte';
	import Answer from '$lib/components/Answer.svelte';
	import Pagination from '$lib/components/Pagination.svelte';

	import { request } from '$lib/modules/api.svelte';
	import Toast from '$lib/components/Toast.svelte';

	let { data }: PageProps = $props();
	let { thread } = data;

	let show_more: Record<number, boolean> = $state({});
</script>

<div class="thread-view mx-auto my-8 grid w-3/5 gap-6">
	{#snippet reply_button(onclick: HTMLButtonAttributes['onclick'])}
		<button
			class="w-fit cursor-pointer rounded-full bg-sky-800 px-4 py-2 font-bold text-white"
			{onclick}
		>
			Reply (TBD)
		</button>
	{/snippet}

	<div class="flex h-full flex-col items-end gap-4">
		<Thread {thread} />
		<div class="flex w-full justify-end">
			{@render reply_button(() => {})}
		</div>
	</div>

	<div class="flex w-full flex-col gap-4 *:h-fit">
		{@render inception('threads', thread.id)}
		{#snippet inception(parent: 'threads' | 'answers', id: number, depth: number = 1)}
			<Pagination href="/api/v1/{parent}/{id}/answers">
				{#snippet loading()}
					{#each { length: 5 }}
						<Answer />
					{/each}
				{/snippet}

				{#snippet children(resource)}
					{#await request<API.Answer>(resource)}
						<Answer />
					{:then answer}
						<div
							style="margin-left: {depth < 5 ? 3 : 1}rem;"
							class="flex h-fit flex-col items-stretch gap-5"
						>
							<div class="w-full">
								<Answer {answer} />
							</div>

							<div class="flex w-full justify-between">
								<button onclick={() => (show_more[answer.id] = true)} class="cursor-pointer">
									Show more
								</button>

								{@render reply_button(() => {})}
							</div>

							{#if show_more[answer.id]}
								{@render inception('answers', answer.id, depth + 1)}
							{/if}
						</div>
					{:catch error}
						<Toast message={error.message} --bg-color="red" --color="black" />
					{/await}
				{/snippet}
			</Pagination>
		{/snippet}
	</div>
</div>

<style>
	.thread-view {
		grid-template-rows: auto auto;
	}
</style>
