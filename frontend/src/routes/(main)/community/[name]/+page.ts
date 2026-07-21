import type { PageLoad } from './$types';

import { redirect } from '@sveltejs/kit';
import { resolve } from '$app/paths';

export const load = (async ({ params }) => {
	redirect(301, resolve('/(main)/community/[name]/threads', params));
}) satisfies PageLoad;
