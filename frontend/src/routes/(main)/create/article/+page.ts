import type { PageLoad } from './$types';
import type { Paginated, ResourceLink } from '$lib/types/api';

import { ApiError, request } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';

export const load = (async ({ fetch, url }) => {
	let tags;
	try {
		tags = (
			await request<Paginated<string>>(
				'/api/tags/' as ResourceLink,
				{ type: 'tag', subtype: 'list' },
				undefined,
				fetch
			)
		).results;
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
