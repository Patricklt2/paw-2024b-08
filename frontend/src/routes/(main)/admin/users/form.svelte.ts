import { ApiError, request } from '$lib/modules/api.svelte';
import forms from '$lib/modules/forms.svelte';
import type { ResourceLink } from '$lib/types/api';
import { fail } from '@sveltejs/kit';

async function handler(form: FormData) {
	const name = form.get('name');

	try {
		const response = await request.auth<{ results: ResourceLink<'users'>[] }>(
			`/api/v1/search/users?search=${name}` as ResourceLink
		);
		return { users: response.results, name };
	} catch (e) {
		if (e instanceof ApiError) {
			return fail(e.status, { status: e.status });
		}
		return fail(500, { status: 500 });
	}
}

export const { form, onsubmit } = forms<typeof handler>(handler);
