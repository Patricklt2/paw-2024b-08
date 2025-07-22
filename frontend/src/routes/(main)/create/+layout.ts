import type { LayoutLoad } from './$types';
import { current_user } from '$lib/modules/api.svelte';
import { redirect } from '@sveltejs/kit';
import { base } from '$app/paths';

export const load = (async ({ fetch }) => {
	const user = await current_user(fetch);
	if (!user) {
		redirect(303, `${base}/login`);
	}

	if (user.roles.includes('BLOCKED')) {
		redirect(303, `${base}/blocked`);
	}

	return { user };
}) satisfies LayoutLoad;
