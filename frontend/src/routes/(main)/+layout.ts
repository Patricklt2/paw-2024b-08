import type { LayoutLoad } from './$types';

import forms from '$lib/modules/forms.svelte';
import { current_user } from '$lib/modules/api.svelte';

import { goto } from '$app/navigation';
import { page } from '$app/state';
import { resolve } from '$app/paths';

async function handle(form: FormData) {
	const search = form.get('search') as string | null;

	// Use a copy of the current url, don't overwrite the values
	// goto will take care of applying the right redirects
	const url = new URL(page.url);

	url.pathname = resolve('/search');
	url.searchParams.set('search', search ?? '');
	url.searchParams.delete('order');

	// eslint-disable-next-line svelte/no-navigation-without-resolve
	await goto(url);

	return { search };
}

export const load = (async () => {
	return {
		user: await current_user(false, fetch),
		searchbar: forms<typeof handle>(handle)
	};
}) satisfies LayoutLoad;
