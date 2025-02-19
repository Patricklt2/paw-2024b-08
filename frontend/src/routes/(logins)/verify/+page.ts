import { error, redirect } from '@sveltejs/kit';
import type { PageLoad } from './$types';
import { base } from '$app/paths';
import { ApiError, send } from '$lib/modules/api.svelte';

export const load = (async ({ fetch, url }) => {
	const user = url.searchParams.get('user');
	const token = url.searchParams.get('token');

	if (!user || !token) {
		error(400);
	}

	const body = new FormData();
	body.append('user', user);
	body.append('token', token);

	try {
		await send(
			'/api/v1/users/validate',
			{
				method: 'POST',
				body
			},
			fetch
		);
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status);
		}

		error(500);
	}

	redirect(303, `${base}?verified`);
}) satisfies PageLoad;
