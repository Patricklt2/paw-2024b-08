import type { Actions, PageServerLoad } from './$types';

import { fail } from '@sveltejs/kit';

export const load = (async ({ cookies }) => {
	return {
		secret: cookies.get('secret')
	};
}) satisfies PageServerLoad;

// https://svelte.dev/docs/kit/form-actions
export const actions = {
	default: async ({ request, cookies, fetch }) => {
		const data = await request.formData();
		const secret = data.get('secret');

		if (typeof secret !== 'string' || !secret.length) {
			return fail(400, {
				error: 'Secret is required'
			});
		}

		// API login logic
		fetch('https://example.com/login');

		cookies.set('secret', secret, { path: '/', maxAge: 10 });

		return {
			success: true
		};
	}
} satisfies Actions;
