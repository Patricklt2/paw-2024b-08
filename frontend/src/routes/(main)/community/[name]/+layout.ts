import type { Community } from '$lib/types/api';
import type { LayoutLoad } from './$types';

import { error } from '@sveltejs/kit';
import { ApiError, request } from '$lib/modules/api.svelte';

export const load = (async ({ params, fetch }) => {
	const { name } = params;

	try {
		const community = await request<Community>(
			`/api/communities/${name}`,
			{ type: 'community' },
			undefined,
			fetch
		);

		return { community };
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status, e.message);
		} else {
			error(500);
		}
	}
}) satisfies LayoutLoad;
