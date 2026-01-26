import { ApiError, create, register } from '$lib/modules/api.svelte';
import { fail, redirect } from '@sveltejs/kit';
import { base } from '$app/paths';

import forms from '$lib/modules/forms.svelte';

async function handler(form: FormData) {
	const email = form.get('email');

	try {
		await register(form, fetch);
	} catch (error) {
		if (error instanceof ApiError) {
			const { status, message } = error;
			return fail(status, {
				email,
				error: { message, status }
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

	redirect(303, `${base}/?created`);
}

export const { onsubmit, form } = forms<typeof handler>(handler);
