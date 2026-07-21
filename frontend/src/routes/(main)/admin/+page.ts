import type { PageLoad } from './$types';

import { redirect } from '@sveltejs/kit';
import { resolve } from '$app/paths';

export const load = (async () => {
	redirect(301, resolve('/admin/users'));
}) satisfies PageLoad;
