<script lang="ts">
	import type * as API from '$lib/types/api';

	import Toast from './Toast.svelte';
	import UserBox from './UserBox.svelte';
	import Markdown from './Markdown.svelte';
	import Options from './Options.svelte';

	import { del, exists, put, request } from '$lib/modules/api.svelte';
	import { base } from '$app/paths';
	import { goto } from '$app/navigation';
	import { version } from '$app/environment';

	import * as m from '$lib/paraglide/messages.js';

	interface Params {
		/** Whether the answer is correct (defaults to false) */
		correct?: boolean;
		/** Whether the user is the owner of the answer (mark correct button) */
		owner?: boolean;
		/** The thread to display (undefined or null if loading) */
		answer?: API.Answer | null;
		/**
		 * Callback when the correct button is clicked
		 *
		 * @param id The answer ID to mark as correct
		 */
		oncorrect?: (id: number) => void;
	}

	let { answer, correct = false, owner = false, oncorrect }: Params = $props();

	let user = $derived(request<API.User>(answer?.links.user ?? null, { type: 'user' }));
	let meta = $derived(
		request<API.AnswerMetadata>(answer?.links.meta ?? null, { type: 'answer', subtype: 'meta' })
	);
	let vote = $derived(answer ? exists(answer.links.upvote) : null);

	let error: string | null = $state(null);
	async function upvote() {
		if (!answer) return;

		const currentMeta = await meta;

		try {
			[vote, meta] = [
				Promise.resolve(true), 
				Promise.resolve({ ...currentMeta, upvotes: currentMeta.upvotes + 1 })
			];
			await put(answer.links.upvote);
		} catch (e) {
			console.error(e);
			error = 'Failed to upvote answer';
			[vote, meta] = [
				Promise.resolve(false), 
				Promise.resolve({ ...currentMeta, upvotes: currentMeta.upvotes - 1 })
			];
		}
	}

	async function delvote() {
		if (!answer) return;
		
		const currentMeta = await meta;

		try {
			[vote, meta] = [
				Promise.resolve(false), 
				Promise.resolve({ ...currentMeta, upvotes: currentMeta.upvotes - 1 })
			];

			await del(answer.links.upvote);
		} catch (e) {
			console.error(e);
			error = 'Failed to remove upvote';
			[vote, meta] = [
				Promise.resolve(true), 
				Promise.resolve({ ...currentMeta, upvotes: currentMeta.upvotes + 1 })
			];
		}
	}

	let showOptions: boolean = $state(false);

	async function remove() {
		if (!answer) return;

		try {
			await del(answer.links.self);
			await goto(`${base}?deleted`);
		} catch (e) {
			console.error(e);
		}
	}
</script>

{#if showOptions}
	<Options
		resource="answers/{answer?.id}"
		ondelete={remove}
		onclose={() => (showOptions = false)}
	/>
{/if}

<div class="answer grid size-full gap-4 rounded-2xl bg-slate-200 p-4">
	<div class="ml-4 flex w-fit gap-4">
		{#if !answer}
			<UserBox position="right" />
		{:else}
			{@const subtitle = new Date(answer.created_at).toLocaleDateString()}

			{#if correct || owner}
				<div class="w-full">
					{#if correct}
						<img
							src="{base}/cached/ticks/solved.png?v={version}"
							alt="Solved"
							class="mt-2 size-8"
						/>
					{:else if owner}
						<button onclick={() => oncorrect?.(answer.id)} title="Mark as correct">
							<img
								src="{base}/cached/ticks/pending.png?v={version}"
								alt="Pending"
								class="mt-2 size-8 cursor-pointer"
							/>
						</button>
					{/if}
				</div>
			{/if}

			{#await user}
				<UserBox {subtitle} position="right" />
			{:then user}
				<UserBox {user} {subtitle} position="right" />
			{:catch error}
				<UserBox subtitle={`${m.error()} ${error}`} position="right" />
			{/await}
		{/if}
	</div>
	<div>
		<!-- svelte-ignore a11y_no_static_element_interactions -->
		<!-- svelte-ignore a11y_click_events_have_key_events -->
		<svg
			data-testid="options-button"
			xmlns="http://www.w3.org/2000/svg"
			fill="none"
			viewBox="0 0 24 24"
			stroke-width="1.5"
			stroke="currentColor"
			class="size-8 cursor-pointer rounded-full p-2 transition-colors hover:bg-slate-300 dark:hover:bg-gray-800"
			onclick={() => (showOptions = true)}
		>
			<path
				stroke-linecap="round"
				stroke-linejoin="round"
				d="M12 6.75a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5ZM12 12.75a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5ZM12 18.75a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5Z"
			/>
		</svg>
	</div>
	<div class="row-start-2 pl-4">
		{#if !answer}
			<div
				class="flex h-full flex-col justify-center gap-4 py-2 motion-safe:animate-pulse"
				data-testid="skeleton-container"
			>
				<div
					class="h-2 w-full rounded-full bg-gray-200 dark:bg-gray-700"
					data-testid="skeleton-line"
				></div>
				<div
					class="h-2 w-3/5 rounded-full bg-gray-200 dark:bg-gray-700"
					data-testid="skeleton-line"
				></div>
			</div>
		{:else}
			{@const value = `${answer.body}\n\n${answer.links.images.map((url, i) => `![${i}](${url})`).join('\n')}`}
			<Markdown {value} />
		{/if}
	</div>
	<div class="row-start-2 mb-2 flex flex-col items-center justify-end gap-2">
		{#await meta then data}
			<p>{data.upvotes}</p>
		{/await}
		{#await vote}
			{@render disabled()}
		{:then v}
			<button
				data-testid="upvote-test"
				onclick={v ? delvote : upvote}
				aria-label={v ? 'Remove upvote' : 'Upvote'}
			>
				<svg
					xmlns="http://www.w3.org/2000/svg"
					fill={v ? 'currentColor' : 'none'}
					viewBox="0 0 24 24"
					stroke-width="1.5"
					stroke="currentColor"
					class="size-6 cursor-pointer transition-colors {v
						? 'hover:text-red-500'
						: 'hover:text-blue-500'}"
				>
					<path
						stroke-linecap="round"
						stroke-linejoin="round"
						d="M6.633 10.25c.806 0 1.533-.446 2.031-1.08a9.041 9.041 0 0 1 2.861-2.4c.723-.384 1.35-.956 1.653-1.715a4.498 4.498 0 0 0 .322-1.672V2.75a.75.75 0 0 1 .75-.75 2.25 2.25 0 0 1 2.25 2.25c0 1.152-.26 2.243-.723 3.218-.266.558.107 1.282.725 1.282m0 0h3.126c1.026 0 1.945.694 2.054 1.715.045.422.068.85.068 1.285a11.95 11.95 0 0 1-2.649 7.521c-.388.482-.987.729-1.605.729H13.48c-.483 0-.964-.078-1.423-.23l-3.114-1.04a4.501 4.501 0 0 0-1.423-.23H5.904m10.598-9.75H14.25M5.904 18.5c.083.205.173.405.27.602.197.4-.078.898-.523.898h-.908c-.889 0-1.713-.518-1.972-1.368a12 12 0 0 1-.521-3.507c0-1.553.295-3.036.831-4.398C3.387 9.953 4.167 9.5 5 9.5h1.053c.472 0 .745.556.5.96a8.958 8.958 0 0 0-1.302 4.665c0 1.194.232 2.333.654 3.375Z"
					/>
				</svg>
			</button>
		{:catch}
			{@render disabled()}
		{/await}

		{#snippet disabled()}
			<svg
				xmlns="http://www.w3.org/2000/svg"
				fill="none"
				viewBox="0 0 24 24"
				stroke-width="1.5"
				stroke="currentColor"
				class="size-6 text-slate-500"
			>
				<path
					stroke-linecap="round"
					stroke-linejoin="round"
					d="M6.633 10.25c.806 0 1.533-.446 2.031-1.08a9.041 9.041 0 0 1 2.861-2.4c.723-.384 1.35-.956 1.653-1.715a4.498 4.498 0 0 0 .322-1.672V2.75a.75.75 0 0 1 .75-.75 2.25 2.25 0 0 1 2.25 2.25c0 1.152-.26 2.243-.723 3.218-.266.558.107 1.282.725 1.282m0 0h3.126c1.026 0 1.945.694 2.054 1.715.045.422.068.85.068 1.285a11.95 11.95 0 0 1-2.649 7.521c-.388.482-.987.729-1.605.729H13.48c-.483 0-.964-.078-1.423-.23l-3.114-1.04a4.501 4.501 0 0 0-1.423-.23H5.904m10.598-9.75H14.25M5.904 18.5c.083.205.173.405.27.602.197.4-.078.898-.523.898h-.908c-.889 0-1.713-.518-1.972-1.368a12 12 0 0 1-.521-3.507c0-1.553.295-3.036.831-4.398C3.387 9.953 4.167 9.5 5 9.5h1.053c.472 0 .745.556.5.96a8.958 8.958 0 0 0-1.302 4.665c0 1.194.232 2.333.654 3.375Z"
				/>
			</svg>
		{/snippet}
	</div>
</div>

{#if error}
	<Toast message={error} --bg-color="red" --color="black" />
{/if}

<style>
	.answer {
		grid-template-rows: auto 1fr;
		grid-template-columns: 1fr auto;
	}
</style>
