import type { PageLoad } from './$types';
import type { Thread } from '$lib/types/api';

import { ApiError, request } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';

export const load = (async ({ params, fetch }) => {
	try {
		const thread = await request<Thread>(`/api/threads/${params.id}`, { type: 'thread' }, fetch);
		return { thread };
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status, e.message);
		} else {
			error(500);
		}
	}
}) satisfies PageLoad;
