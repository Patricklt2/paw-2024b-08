<script lang="ts">
	import type { EventHandler } from 'svelte/elements';
	import type { Snippet } from 'svelte';
	import type { TagsInputs } from '$lib/paraglide/messages';
	import MultiSelect from 'svelte-multiselect';
	import Markdown from '$lib/components/Markdown.svelte';
	import * as m from '$lib/paraglide/messages';

	interface Props {
		heading: string;
		formState: () => { error?: { message: string } } | undefined;
		onsubmit: EventHandler<SubmitEvent, HTMLFormElement>;
		oninput?: EventHandler<Event, HTMLFormElement>;
		submitText?: string;

		showTitle?: boolean;
		titleLabel?: string;
		titleName?: string;

		showTags?: boolean;
		tagsData?: string[];

		showMarkdown?: boolean;
		markdownLabel?: string;

		showDescription?: boolean;
		descriptionLabel?: string;
		descriptionName?: string;

		showImage?: boolean;
		imageLabel?: string;
		imageName?: string;

		children?: Snippet;
	}

	let {
		heading,
		formState,
		onsubmit,
		oninput,
		submitText = m.create_button(),

		showTitle = false,
		titleLabel = m.create_title(),
		titleName = 'title',

		showTags = false,
		tagsData = [],

		showMarkdown = false,
		markdownLabel = 'Content',

		showDescription = false,
		descriptionLabel = m.create_description(),
		descriptionName = 'description',

		showImage = false,
		imageLabel = m.create_image(),
		imageName = 'image',

		children
	}: Props = $props();

	let title = $state('');
	let body = $state('');
	let image = $state(null as string | null);

	let options = $derived(
		tagsData.map((tag) => ({ label: m.tags({ tag: tag as TagsInputs['tag'] }), value: tag }))
	);
	let selected = $state([] as typeof options);
</script>

<div class="flex h-full w-full items-center justify-center p-6">
	<div
		class="flex h-fit w-full max-w-4xl flex-col items-center rounded-4xl bg-white p-8 shadow-lg dark:bg-slate-800 dark:text-gray-200"
	>
		<h1 class="mb-6 text-3xl font-bold text-slate-900 dark:text-gray-300">{heading}</h1>

		<form {onsubmit} {oninput} class="flex w-full flex-col items-center gap-6">
			{#if showTitle}
				<div class="flex w-full flex-col gap-2">
					<label for={titleName} class="ml-2 text-lg font-bold text-slate-700 dark:text-gray-300">
						{titleLabel}
					</label>
					<input
						type="text"
						bind:value={title}
						required
						name={titleName}
						id={titleName}
						placeholder={titleLabel}
						class="w-full rounded-2xl border-2 border-gray-200 bg-gray-50 p-2 text-lg transition-all
                        focus:border-sky-600 focus:bg-white focus:outline-none dark:border-slate-600 dark:bg-slate-700
						dark:text-gray-200 dark:focus:border-sky-400 dark:focus:bg-slate-800"
					/>
				</div>
			{/if}

			{#if showTags}
				<div class="multiselect-wrapper flex w-full flex-col gap-2">
					<h3 class="ml-2 text-lg font-bold text-slate-700 dark:text-gray-300">
						{m.create_tags()}
					</h3>
					<MultiSelect
						bind:selected
						{options}
						maxSelect={10}
						required
						placeholder={m.create_tags()}
					/>
				</div>
			{/if}

			{#if showMarkdown}
				<div class="flex w-full flex-col gap-2">
					<h3 class="ml-2 text-lg font-bold text-slate-700 dark:text-gray-300">{markdownLabel}</h3>
					<div
						class="h-64 w-full overflow-hidden rounded-3xl border-2 border-gray-200 bg-gray-50 transition-all
                    		focus-within:border-sky-600 focus-within:bg-white dark:border-slate-600 dark:bg-slate-700
							dark:focus-within:border-sky-400 dark:focus-within:bg-slate-800"
					>
						<Markdown bind:value={body} editor />
					</div>
				</div>
			{/if}

			{#if showDescription}
				<div class="flex w-full flex-col gap-2">
					<label
						for={descriptionName}
						class="ml-2 text-lg font-bold text-slate-700 dark:text-gray-300"
					>
						{descriptionLabel}
					</label>
					<textarea
						name={descriptionName}
						id={descriptionName}
						required
						class="h-32 w-full resize-none rounded-3xl border-2 border-gray-200 bg-gray-50 p-4 text-lg transition-all
                        focus:border-sky-600 focus:bg-white focus:outline-none dark:border-slate-600 dark:bg-slate-700 dark:text-gray-200
						dark:focus:border-sky-400 dark:focus:bg-slate-800"
					></textarea>
				</div>
			{/if}

			{#if showImage}
				<div class="flex w-full flex-col gap-2">
					<h3 class="ml-2 text-lg font-bold text-slate-700 dark:text-gray-300">
						{imageLabel}
					</h3>
					<label
						for={imageName}
						class="flex cursor-pointer items-center justify-center gap-2 rounded-3xl border-2 border-dashed border-gray-300
                        bg-gray-50 py-6 text-gray-500 transition-all hover:bg-gray-100 hover:text-gray-700
						dark:border-slate-500 dark:bg-slate-700 dark:text-gray-400 dark:hover:bg-slate-600 dark:hover:text-gray-200"
					>
						<span class="font-medium">{m.upload_image()}</span>
						{#if image}
							<svg
								xmlns="http://www.w3.org/2000/svg"
								fill="none"
								viewBox="0 0 24 24"
								stroke-width="2"
								stroke="currentColor"
								class="size-6 stroke-green-500"
							>
								<path
									stroke-linecap="round"
									stroke-linejoin="round"
									d="M9 12.75 11.25 15 15 9.75M21 12c0 1.268-.63 2.39-1.593 3.068a3.745 3.745 0 0 1-1.043 3.296 3.745 3.745 0 0 1-3.296 1.043A3.745 3.745 0 0 1 12 21c-1.268 0-2.39-.63-3.068-1.593a3.746 3.746 0 0 1-3.296-1.043 3.745 3.745 0 0 1-1.043-3.296A3.745 3.745 0 0 1 3 12c0-1.268.63-2.39 1.593-3.068a3.745 3.745 0 0 1 1.043-3.296 3.746 3.746 0 0 1 3.296-1.043A3.746 3.746 0 0 1 12 3c1.268 0 2.39.63 3.068 1.593a3.746 3.746 0 0 1 3.296 1.043 3.746 3.746 0 0 1 1.043 3.296A3.745 3.745 0 0 1 21 12Z"
								/>
							</svg>
						{/if}
						<input type="file" name={imageName} id={imageName} class="hidden" bind:value={image} />
					</label>
				</div>
			{/if}

			{#if formState()?.error}
				<div
					class="w-full rounded-2xl border border-red-100 bg-red-50 p-4 text-center dark:border-red-900 dark:bg-red-900/30"
				>
					<p class="font-medium text-red-600">{formState()?.error?.message}</p>
				</div>
			{/if}

			<button
				type="submit"
				class="w-fit min-w-64 cursor-pointer rounded-full bg-sky-800 px-10 py-2 text-xl font-bold
                text-white transition-all hover:bg-sky-700 hover:shadow-md active:scale-95"
			>
				{submitText}
			</button>

			{#if showMarkdown}
				<input type="hidden" name="body" id="body" value={body} />
			{/if}
			{#if showTags}
				{#each selected as tag (tag.value)}
					<input type="hidden" name="tags" id="tags" value={tag.value} />
				{/each}
			{/if}

			{@render children?.()}
		</form>
	</div>
</div>

<style>
	/* Light mode */
	:global(.multiselect-wrapper) {
		--sms-bg: var(--color-gray-50);
		--sms-border: 2px solid var(--color-gray-200);
		--sms-border-radius: 1rem;
		--sms-padding: 0.5rem;
		--sms-focus-border: 2px solid var(--color-sky-600);
		--sms-options-bg: var(--color-white);
		--sms-options-border-radius: 0.5rem;
		--sms-active-bg: var(--color-gray-100);
	}

	/* Dark mode */
	@media (prefers-color-scheme: dark) {
		:global(.multiselect-wrapper) {
			--sms-bg: var(--color-slate-700);
			--sms-border: 2px solid var(--color-slate-600);
			--sms-text-color: var(--color-gray-200);
			--sms-options-bg: var(--color-slate-800);
			--sms-selected-bg: var(--color-slate-600);
			--sms-selected-text-color: var(--color-gray-200);
			--sms-active-bg: var(--color-slate-700);
			--sms-focus-border: 2px solid var(--color-sky-400);
			--sms-placeholder-color: var(--color-gray-400);
		}
	}
</style>
