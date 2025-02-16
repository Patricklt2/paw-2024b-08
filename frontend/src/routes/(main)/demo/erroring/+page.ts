import { error } from '@sveltejs/kit';
import type { PageLoad } from './$types';

export const load = (async () => {
	// Here you fetch the REST API
	const success = Math.random() > 0.5;

	if (!success) {
		error(404, 'Test');
	}

	return { id: 7 };
}) satisfies PageLoad;
