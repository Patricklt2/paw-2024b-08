import type { PageLoad } from './$types';
import type { Paginated, ResourceLink, Tag } from '$lib/types/api';

import { ApiError, request } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';

export const load = (async ({ fetch, parent }) => {
	let tags;
	try {
		tags = (
			await request<Paginated<Tag>>(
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

	const { searchbar } = await parent();

	return {
		tags,
		searchbar
	};
}) satisfies PageLoad;
