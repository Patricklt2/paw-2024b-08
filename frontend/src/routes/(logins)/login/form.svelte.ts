import { ApiError, login } from '$lib/modules/api.svelte';
import { fail, redirect } from '@sveltejs/kit';
import { resolve } from '$app/paths';

import forms from '$lib/modules/forms.svelte';

async function handler(form: FormData) {
	const email = form.get('email');

	try {
		await login(form, fetch);
	} catch (error) {
		if (error instanceof ApiError) {
			return fail(error.status, {
				email,
				error
			});
		}

		console.error(error);
		return fail(500, {
			email,
			error: {
				message: 'An unexpected error occurred',
				status: 500
			}
		});
	}

	redirect(303, resolve('/'));
}

export const { onsubmit, form } = forms<typeof handler>(handler);
