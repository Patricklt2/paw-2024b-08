import type { PageLoad } from './$types';
import type { Thread } from '$lib/types/api';

import { ApiError, request } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';

export const load = (async ({ params, fetch, parent }) => {
	try {
		const thread = await request<Thread>(
			`/api/threads/${params.id}`,
			{ type: 'thread' },
			undefined,
			fetch
		);

		const { user } = await parent();

		return { thread, owner: thread.links.user === user?.links.self };
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status, e.message);
		} else {
			error(500);
		}
	}
}) satisfies PageLoad;
