import type { LayoutLoad } from './$types';

import { redirect } from '@sveltejs/kit';
import { base } from '$app/paths';

export const load = (async ({ parent }) => {
	if ((await parent()).user) {
		redirect(303, base);
	}
}) satisfies LayoutLoad;
