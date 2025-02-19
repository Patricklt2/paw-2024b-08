import type { PageLoad } from './$types';
import type { ResourceLink } from '$lib/types/api';

import { ApiError, request } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';

export const load = (async ({ fetch, url }) => {
	let tags;
	try {
		tags = (await request<{ results: string[] }>('/api/v1/tags/' as ResourceLink, fetch)).results;
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status);
		}

		error(500);
	}

	const community = url.searchParams.get('community');

	if (!community) {
		error(400);
	}

	return {
		tags,
		community
	};
}) satisfies PageLoad;
