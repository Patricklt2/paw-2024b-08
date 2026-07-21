import type { PageLoad } from './$types';
import type { Thread } from '$lib/types/api';

import { ApiError, request } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';

export const load = (async ({ params, fetch, parent }) => {
	try {
		const r = request<Thread>({ type: 'thread', params }, undefined, fetch);
		const p = parent();

		Promise.all([r, p]);

		const thread = await r;
		const { user } = await p;

		return { thread, owner: thread.links.user === user?.links.self };
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status, e.message);
		} else {
			error(500);
		}
	}
}) satisfies PageLoad;
