import type { LayoutLoad } from './$types';

import { current_user } from '$lib/modules/api.svelte';
import { redirect } from '@sveltejs/kit';

export const load = (async () => {
	if (await current_user(fetch)) {
		redirect(303, '/');
	}
}) satisfies LayoutLoad;
