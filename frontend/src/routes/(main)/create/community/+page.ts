import type { PageLoad } from './$types';
import type { Paginated, Tag } from '$lib/types/api';

import { request, ApiError } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';

export const load = (async ({ fetch, parent }) => {
	let tags;
	try {
		tags = (await request<Paginated<Tag>>({ type: 'tag', subtype: 'list' }, undefined, fetch))
			.results;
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
