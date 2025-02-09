<script lang="ts">
	import { send } from '$lib/modules/api.svelte';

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
				async upload(file) {
					console.log('Uploading file:', file);

					const body = new FormData();
					body.append('image', file);

					try {
						const response = await send.auth('/api/v1/images', {
							method: 'POST',
							body
						});

						return response.headers.get('Location');
					} catch (e) {
						console.error('Ups', e);
						return null;
					}
				}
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
