<!-- <script lang="ts">
	import DOMPurify from 'isomorphic-dompurify';
	import { marked } from 'marked';

	import 'github-markdown-css/github-markdown.css';

	interface Params {
		/** The markdown content */
		input: string;
	}

	let { input }: Params = $props();
</script>

<div class="markdown-body size-full">
	{#await marked.parse(input) then md}
		{@html DOMPurify.sanitize(md)}
	{/await}
</div> -->

<script lang="ts">
	import { Carta, MarkdownEditor, Markdown } from 'carta-md';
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

	const carta = new Carta({
		sanitizer: DOMPurify.sanitize,
		extensions: [
			code(),
			emoji(),
			slash(),
			attachment({
				supportedMimeTypes: ['image/png', 'image/jpeg', 'image/gif'],
				async upload(file) {
					console.log('Uploading file:', file);
					return 'http://pawserver.it.itba.edu.ar/paw-2024b-08/api/images/11';
				}
			})
		]
	});

	interface Params {
		/** The markdown content */
		value: string;
		/** Wheter to enable editing, defaults to false */
		editor: boolean;
	}

	let { value = $bindable(), editor = false }: Params = $props();
</script>

{#if editor}
	<MarkdownEditor {carta} bind:value />
{:else}
	<Markdown {carta} {value} />
{/if}
