import type { PageLoad } from './$types';
import { error } from '@sveltejs/kit';

export const load = (async ({ url }) => {
	const thread = url.searchParams.get('thread');
	const answer = url.searchParams.get('answer');

	if (!thread && !answer) {
		error(400);
	}

	if (!!thread && !!answer) {
		error(400);
	}

	return { thread, answer };
}) satisfies PageLoad;
