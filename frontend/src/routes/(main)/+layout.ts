import type { LayoutLoad } from './$types';

import forms from '$lib/modules/forms.svelte';
import { goto } from '$app/navigation';
import { base } from '$app/paths';

async function handle(form: FormData) {
	await goto(`${base}/search`);

	const search = form.get('search') as string | null;
	return { search };
}

export const load = (async () => {
	return {
		searchbar: forms<typeof handle>(handle)
	};
}) satisfies LayoutLoad;
