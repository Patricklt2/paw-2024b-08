import type { PageLoad } from './$types';

import { redirect } from '@sveltejs/kit';
import { base } from '$app/paths';

export const load = (async () => {
	redirect(303, base);
}) satisfies PageLoad;
