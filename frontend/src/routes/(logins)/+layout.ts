import type { LayoutLoad } from './$types';

import { current_user } from '$lib/modules/api.svelte';
import { redirect } from '@sveltejs/kit';
import { base } from '$app/paths';

export const load = (async ({ fetch }) => {
	if (await current_user(fetch)) {
		redirect(303, base);
	}
}) satisfies LayoutLoad;
