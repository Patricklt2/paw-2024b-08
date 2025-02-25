import type { LayoutLoad } from './$types';

import { current_user } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';

export const load = (async () => {
	if (!(await current_user())?.roles?.includes('ADMIN')) {
		error(401);
	}
}) satisfies LayoutLoad;
