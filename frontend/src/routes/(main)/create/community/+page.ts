import type { PageLoad } from './$types';
import type { ResourceLink } from '$lib/types/api';

import { request, ApiError } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';

export const load = (async ({ fetch, parent }) => {
	let tags;
	try {
		tags = (await request<{ results: string[] }>('/api/v1/tags/' as ResourceLink, fetch)).results;
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status);
		}

		error(500);
	}

	const { user } = await parent();

	if (!user.roles.includes('ADMIN')) {
		error(403);
	}

	return { tags };
}) satisfies PageLoad;
