import type { LayoutLoad } from './$types';

import { current_user } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';

export const load = (async ({ fetch }) => {
	if (!(await current_user(fetch))?.roles?.includes('ADMIN')) {
		error(401);
	}
}) satisfies LayoutLoad;
