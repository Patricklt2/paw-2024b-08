import type { LayoutLoad } from './$types';

import { current_user } from '$lib/modules/api.svelte';

import { redirect } from '@sveltejs/kit';
import { resolve } from '$app/paths';

export const load = (async ({ fetch }) => {
	const user = await current_user(true, fetch);
	if (!user) {
		redirect(303, resolve('/login'));
	}

	if (user.blocked) {
		redirect(303, resolve('/blocked'));
	}

	return { user };
}) satisfies LayoutLoad;
