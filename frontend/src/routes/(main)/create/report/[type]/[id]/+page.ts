import type { PageLoad } from './$types';

import { error } from '@sveltejs/kit';

export const load = (async ({ params }) => {
	if (!['threads', 'answers', 'articles'].includes(params.type)) {
		error(404);
	}

	return {
		params
	};
}) satisfies PageLoad;
