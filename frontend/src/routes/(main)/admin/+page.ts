import { redirect } from '@sveltejs/kit';
import type { PageLoad } from './$types';
import { base } from '$app/paths';

export const load = (async () => {
	redirect(301, `${base}/admin/users`);
}) satisfies PageLoad;
