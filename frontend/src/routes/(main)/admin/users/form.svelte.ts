import { goto } from '$app/navigation';
import { page } from '$app/state';
import forms from '$lib/modules/forms.svelte';

async function handler(form: FormData) {
	const search = form.get('search')?.toString() ?? '';

	const url = new URL(page.url);

	if (search) {
		url.searchParams.set('search', search);
	} else {
		url.searchParams.delete('search');
	}

	// eslint-disable-next-line svelte/no-navigation-without-resolve
	await goto(url, { keepFocus: true, noScroll: true });

	return { search };
}

export const { form, onsubmit, reset } = forms<typeof handler>(handler);
