import type { PageLoad } from './$types';

import { error, redirect } from '@sveltejs/kit';
import { resolve } from '$app/paths';

import { ApiError, verify } from '$lib/modules/api.svelte';

export const load = (async ({ fetch, url }) => {
	const user = url.searchParams.get('user');
	const token = url.searchParams.get('token');

	if (!user || !token) {
		error(400);
	}

	try {
		await verify(user, token, fetch);
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status);
		}

		error(500);
	}

	redirect(303, resolve('/?verified'));
}) satisfies PageLoad;
