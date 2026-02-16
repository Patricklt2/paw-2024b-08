import type { LayoutLoad } from './$types';

import { current_user } from '$lib/modules/api.svelte';

export const load = (async ({ fetch }) => {
	return {
		user: await current_user(false, fetch)
	};
}) satisfies LayoutLoad;

export const prerender = false;
export const ssr = false;
