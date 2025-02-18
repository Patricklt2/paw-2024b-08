import type { PageLoad } from './$types';

import { redirect } from '@sveltejs/kit';
import { base } from '$app/paths';

export const load = (async ({ params }) => {
	redirect(301, `${base}/community/${params.name}/threads`);
}) satisfies PageLoad;
