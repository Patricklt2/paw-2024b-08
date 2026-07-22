<script lang="ts">
	import type { PageProps } from './$types';
	import type * as API from '$lib/types/api';

	import Thread from '$lib/components/Thread.svelte';
	import Answer from '$lib/components/Answer.svelte';
	import Pagination from '$lib/components/Pagination.svelte';

	import { patch, request } from '$lib/modules/api.svelte';
	import { resolve } from '$app/paths';

	import * as m from '$lib/paraglide/messages.js';

	let { data }: PageProps = $props();
	const thread = $derived(data.thread);
	const owner = $derived(data.owner);
	let correct = $derived(thread.links.correct);

	let meta = $derived(
		request<API.ThreadMetadata>(
			thread ? { type: 'thread', subtype: 'meta', link: thread.links.meta } : null
		)
	);

	let show_more: Record<number, boolean> = $state({});
	let optimisticClosed: boolean | null = $state(null);

	async function markCorrect(answer: API.Answer) {
		const form = new FormData();
		form.append('correct', answer.id.toString());

		const before = correct;
		try {
			correct = answer.links.self;
			await patch(thread.links.self, form);
		} catch (e) {
			console.error('Failed to mark correct:', e);
			correct = before;
		}
	}
</script>

<div class="thread-view mx-auto my-8 grid w-3/5 gap-6 dark:text-gray-200">
	{#snippet reply_button(answer?: number)}
		{#await meta then { closed }}
			{@const isClosed = optimisticClosed ?? closed}
			{#if !isClosed}
				<a
					href={resolve(
						`/create/answer?${answer === undefined ? `thread=${thread.id}` : `answer=${answer}`}`
					)}
					class="w-fit cursor-pointer rounded-full bg-sky-800 px-4 py-2 font-bold text-white hover:bg-sky-700"
				>
					{m.thread_reply()}
				</a>
			{/if}
		{/await}
	{/snippet}

	<div class="flex h-full flex-col items-end gap-4">
		<Thread {thread} bind:optimisticClosed />
		<div class="flex w-full justify-end">
			{@render reply_button()}
		</div>
	</div>

	<div class="flex w-full flex-col gap-4 *:h-fit">
		{@render inception(thread)}
		{#snippet inception(parent: API.Thread | API.Answer, depth: number = 1)}
			<Pagination href={parent.links.answers} type="answer">
				{#snippet loading()}
					{#each { length: 5 }}
						<Answer />
					{/each}
				{/snippet}

				{#snippet children(answer: API.Answer)}
					<div
						style="margin-left: {depth < 5 ? 3 : 1}rem;"
						class="flex h-fit flex-col items-stretch gap-5"
					>
						<div class="w-full">
							<Answer
								{answer}
								correct={correct === answer.links.self}
								{owner}
								oncorrect={markCorrect}
							/>
						</div>

						<div class="flex w-full justify-between">
							{#await request<API.AnswerMetadata>( { type: 'answer', subtype: 'meta', link: answer.links.meta } )}
								<div></div>
							{:then data}
								{#if data.answers && !show_more[answer.id]}
									<button
										onclick={() => (show_more[answer.id] = true)}
										class="mx-4 flex h-full cursor-pointer items-center gap-2 text-slate-700 transition-colors hover:text-sky-800 hover:underline dark:text-slate-400 dark:hover:text-sky-300"
									>
										Show more
										<svg
											xmlns="http://www.w3.org/2000/svg"
											viewBox="0 0 16 16"
											fill="currentColor"
											class="size-4"
										>
											<path
												fill-rule="evenodd"
												d="M8 2a.75.75 0 0 1 .75.75v8.69l3.22-3.22a.75.75 0 1 1 1.06 1.06l-4.5 4.5a.75.75 0 0 1-1.06 0l-4.5-4.5a.75.75 0 0 1 1.06-1.06l3.22 3.22V2.75A.75.75 0 0 1 8 2Z"
												clip-rule="evenodd"
											/>
										</svg>
									</button>
								{:else}
									<div></div>
								{/if}
							{/await}

							{@render reply_button(answer.id)}
						</div>

						{#if show_more[answer.id]}
							{@render inception(answer, depth + 1)}
						{/if}
					</div>
					<!-- <Toast message={error.message} --bg-color="red" --color="black" /> -->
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
