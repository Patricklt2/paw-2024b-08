import type { LayoutLoad } from './$types';
import { current_user } from '$lib/modules/api.svelte';
import { redirect } from '@sveltejs/kit';
import { base } from '$app/paths';

export const load = (async () => {
	if (!(await current_user())) {
		redirect(303, `${base}/login`);
	}
}) satisfies LayoutLoad;
