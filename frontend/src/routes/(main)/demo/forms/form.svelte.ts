import forms from '$lib/modules/forms.svelte';
import { fail } from '@sveltejs/kit';

async function handler(form: FormData) {
	console.log(form);
	const name = form.get('name');
	console.log(name);

	if (name !== 'svelte') {
		return fail(400, {
			name
		});
	}

	return {
		success: true
	};
}

export const { form, onsubmit } = forms<typeof handler>(handler);
