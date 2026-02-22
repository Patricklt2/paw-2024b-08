<script lang="ts">
	import { upload } from '$lib/modules/api.svelte';

	import { Carta, MarkdownEditor, Markdown, type Theme } from 'carta-md';
	import { code } from '@cartamd/plugin-code';
	import { emoji } from '@cartamd/plugin-emoji';
	import { slash } from '@cartamd/plugin-slash';
	import { attachment } from '@cartamd/plugin-attachment';

	import DOMPurify from 'isomorphic-dompurify';

	import '$lib/styles/markdown.css';
	import '@cartamd/plugin-code/default.css';
	import '@cartamd/plugin-emoji/default.css';
	import '@cartamd/plugin-slash/default.css';
	import '@cartamd/plugin-attachment/default.css';

	const code_theme: Theme = 'dark-plus';
	const carta = new Carta({
		sanitizer: DOMPurify.sanitize,
		shikiOptions: {
			themes: [code_theme]
		},
		extensions: [
			code({
				theme: code_theme
			}),
			emoji(),
			slash(),
			attachment({
				supportedMimeTypes: ['image/png', 'image/jpeg', 'image/gif'],
				upload
			})
		]
	});

	interface Params {
		/** The markdown content */
		value: string;
		/** Wheter to enable editing, defaults to false */
		editor?: boolean;
	}

	let { value = $bindable(), editor = false }: Params = $props();
</script>

{#if editor}
	<MarkdownEditor {carta} bind:value />
{:else}
	<Markdown {carta} {value} />
{/if}


<style>
    @media (prefers-color-scheme: dark) {
        :global(.carta-theme__default) {
            --carta-bg: transparent;
            background-color: transparent !important;
            color: var(--color-gray-200) !important;
            border-color: transparent !important;
        }

        :global(.carta-theme__default .carta-toolbar) {
            background-color: var(--color-slate-800) !important;
            border-bottom: 1px solid var(--color-slate-600) !important;
            color: var(--color-gray-300) !important;
        }

        :global(.carta-theme__default .carta-toolbar button) {
            color: var(--color-gray-300) !important;
            transition: background-color 0.2s;
        }

        :global(.carta-theme__default .carta-toolbar button:hover) {
            background-color: var(--color-slate-600) !important;
            color: var(--color-white) !important;
        }

        :global(.carta-theme__default textarea),
        :global(.carta-theme__default .carta-viewer) {
            color: var(--color-gray-200) !important;
        }

        :global(.carta-theme__default textarea::-webkit-scrollbar) {
            width: 8px;
        }
        :global(.carta-theme__default textarea::-webkit-scrollbar-track) {
            background: var(--color-slate-800);
        }
        :global(.carta-theme__default textarea::-webkit-scrollbar-thumb) {
            background-color: var(--color-slate-500);
            border-radius: 4px;
        }
    }
</style>