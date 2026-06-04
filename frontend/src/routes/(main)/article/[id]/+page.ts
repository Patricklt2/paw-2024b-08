import type { PageLoad } from './$types';
import type { Article } from '$lib/types/api';

import { ApiError, request } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';

export const load = (async ({ params, fetch }) => {
	try {
		const article = await request<Article>(
			`/api/articles/${params.id}`,
			{ type: 'article' },
			undefined,
			fetch
		);

		return { article };
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status, e.message);
		} else {
			error(500);
		}
	}
}) satisfies PageLoad;
