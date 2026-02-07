import { ApiError, request } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';
import type { LayoutLoad } from './$types';
import type { User } from '$lib/types/api';

export const load = (async ({ fetch, params }) => {
	try {
		const user = await request<User>(`/api/users/${params.username}?b=1`, { type: 'user' }, fetch);
		return { user };
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status, e.message);
		}
		error(500);
	}
}) satisfies LayoutLoad;
