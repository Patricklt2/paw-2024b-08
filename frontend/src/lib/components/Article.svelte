<script lang="ts">
	import type * as API from '$lib/types/api';

	import Tag from './Tag.svelte';
	import UserBox from './UserBox.svelte';
	import Markdown from './Markdown.svelte';

	import { del, request } from '$lib/modules/api.svelte';
	import { resolve } from '$app/paths';

	import * as m from '$lib/paraglide/messages.js';
	import Options from './Options.svelte';
	import { goto } from '$app/navigation';

	interface Params {
		/** Whether to show a preview of the article (shorter body and linked) */
		preview?: boolean;
		/** The article to display (undefined or null if loading) */
		article?: API.Article | null;
	}

	let { article, preview = false }: Params = $props();

	let tags = $derived(
		article?.links.tags.map((link) => request<API.Tag>({ type: 'tag', link })) ?? null
	);
	let user = $derived(
		request<API.User>(article ? { type: 'user', link: article.links.user } : null)
	);
	let comm = $derived(
		request<API.Community>(article ? { type: 'community', link: article.links.community } : null)
	);

	let showOptions: boolean = $state(false);

	async function remove() {
		if (!article) return;

		try {
			await del(article.links.self);
			await goto(resolve('/?deleted'));
		} catch (e) {
			console.error(e);
		}
	}
</script>

{#if showOptions}
	<Options
		resource="articles/{article?.id}"
		ondelete={remove}
		onclose={() => (showOptions = false)}
	/>
{/if}

{#if preview}
	<a
		href={article ? resolve(`/(main)/article/[id]`, { id: article.id.toString() }) : '#'}
		class="size-full"
		style:--body-size="clamp(auto, auto, 6rem)"
		aria-disabled={!article}
		data-testid="preview-test"
	>
		{@render inner()}
	</a>
{:else}
	<div class="contents size-full" style:--body-size="1fr">
		{@render inner()}
	</div>
{/if}

{#snippet inner()}
	<article
		class="article grid size-full gap-y-2 rounded-2xl bg-white p-4 shadow-lg dark:bg-slate-800 dark:text-gray-200"
	>
		<div class="col-span-2 w-full pl-6">
			{#if !article}
				<div
					class="flex h-full flex-col justify-center gap-4 py-2 motion-safe:animate-pulse {!preview
						? 'items-center'
						: ''}"
				>
					<div class="h-3 w-full rounded-full bg-gray-200 dark:bg-gray-700"></div>
					<div class="h-3 w-3/5 rounded-full bg-gray-200 dark:bg-gray-700"></div>
				</div>
			{:else}
				<h3
					class="overflow-hidden pt-2 text-2xl font-bold wrap-break-word text-sky-800 dark:text-sky-300 {!preview
						? 'text-center'
						: ''}"
				>
					{article.title}
				</h3>
				{#await comm then community}
					{#if community}
						<a
							href={resolve('/(main)/community/[name]', community)}
							class="mb-1 flex size-5 items-center text-sm font-semibold text-slate-500 dark:text-slate-400"
						>
							<span
								class="transition-colors hover:text-sky-600 hover:underline dark:hover:text-sky-400"
							>
								{m.community_in_thread_prefix()}{community.name}
							</span>
						</a>
					{/if}
				{/await}
			{/if}
		</div>
		<div class="col-start-3 flex justify-end">
			<!-- svelte-ignore a11y_no_static_element_interactions -->
			<!-- svelte-ignore a11y_click_events_have_key_events -->
			<svg
				xmlns="http://www.w3.org/2000/svg"
				fill="none"
				viewBox="0 0 24 24"
				stroke-width="1.5"
				stroke="currentColor"
				class="size-9 rounded-full p-2 transition-colors hover:bg-slate-300 dark:hover:bg-gray-700"
				data-testid="options-test"
				onclick={(e) => {
					e.preventDefault();
					e.stopPropagation();
					showOptions = true;
				}}
			>
				<path
					stroke-linecap="round"
					stroke-linejoin="round"
					d="M12 6.75a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5ZM12 12.75a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5ZM12 18.75a.75.75 0 1 1 0-1.5.75.75 0 0 1 0 1.5Z"
				/>
			</svg>
		</div>
		<div class="col-span-full row-start-2 w-full px-4">
			{#if !article}
				<div
					class="flex h-full flex-col justify-center gap-2 pr-4 motion-safe:animate-pulse"
					data-testid="skeleton-loader"
				>
					<div class="h-3 w-full rounded-full bg-gray-200 dark:bg-gray-700"></div>
					<div class="h-3 w-full rounded-full bg-gray-200 dark:bg-gray-700"></div>
					<div class="h-3 w-3/5 rounded-full bg-gray-200 dark:bg-gray-700"></div>
				</div>
			{:else if preview}
				{@const lines = article.body.slice(0, 448).split('\n')}
				<div class="relative h-full overflow-hidden">
					<p class="ml-2 overflow-y-hidden text-lg/tight wrap-break-word">
						{#each lines.slice(0, 4) as s, i (i)}
							{s}<br />
						{/each}
					</p>
					{#if article.body.length > 256 || lines.length > 2}
						<div class="pointer-events-none absolute bottom-0 left-0 h-24 w-full">
							<div
								class="absolute inset-0 z-10 bg-linear-to-t from-white/90 to-transparent dark:from-slate-800/90"
							></div>

							<div
								class="absolute inset-0 mask-[linear-gradient(to_bottom,transparent_0%,black_30%)] backdrop-blur-[1px] [-webkit-mask-image:linear-gradient(to_bottom,transparent_0%,black_30%)]"
							></div>

							<div
								class="absolute inset-0 mask-[linear-gradient(to_bottom,transparent_30%,black_60%)] backdrop-blur-[2px] [-webkit-mask-image:linear-gradient(to_bottom,transparent_30%,black_60%)]"
							></div>

							<div
								class="absolute inset-0 mask-[linear-gradient(to_bottom,transparent_60%,black_100%)] backdrop-blur-xs [-webkit-mask-image:linear-gradient(to_bottom,transparent_60%,black_100%)]"
							></div>
						</div>
					{/if}
				</div>
			{:else}
				{@const value = `${article.body}\n\n${article.links.images.map((url, i) => `![${i}](${url})`).join('\n')}`}
				<Markdown {value} />
			{/if}
		</div>
		<div class="row-start-3">
			<div class="flex size-full flex-wrap items-center gap-2 pl-4">
				{#if tags === null}
					{#each { length: 3 }}
						<Tag />
					{/each}
				{:else}
					{#each tags as tp (tp)}
						{#await tp}
							<Tag />
						{:then tag}
							<Tag {tag} />
						{/await}
					{/each}
				{/if}
			</div>
		</div>
		<div class="col-span-2 col-start-2 row-start-3">
			<div class="flex size-full flex-col items-end justify-center">
				{#if !article}
					<UserBox />
				{:else}
					{@const subtitle = new Date(article.created_at).toLocaleDateString()}

					{#await user}
						<UserBox {subtitle} />
					{:then user}
						<UserBox {user} {subtitle} />
					{:catch error}
						<UserBox subtitle={`${m.error()} ${error}`} />
					{/await}
				{/if}
			</div>
		</div>
	</article>
{/snippet}

<style>
	.article {
		grid-template-columns: 1fr auto 3rem;
		grid-template-rows: auto var(--body-size) 3.5rem;
	}
</style>
