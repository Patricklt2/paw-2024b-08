import type { LayoutLoad } from './$types';

import { is_logged } from '$lib/modules/api.svelte';

import { redirect } from '@sveltejs/kit';
import { resolve } from '$app/paths';

export const load = (async () => {
	if (is_logged()) {
		redirect(303, resolve('/'));
	}
}) satisfies LayoutLoad;
