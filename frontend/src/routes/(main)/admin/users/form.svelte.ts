import { ApiError, request } from '$lib/modules/api.svelte';
import forms from '$lib/modules/forms.svelte';
import type { FullUser } from '$lib/types/api';
import { fail } from '@sveltejs/kit';

async function handler(form: FormData) {
	const name = form.get('name');

	try {
		const users = await request.auth<FullUser[]>(`/api/users/?search=${name}`);
		return { users, name };
	} catch (e) {
		if (e instanceof ApiError) {
			return fail(e.status, { status: e.status });
		}
		return fail(500, { status: 500 });
	}
}

export const { form, onsubmit } = forms<typeof handler>(handler);
