import type { LayoutLoad } from './$types';
import type { User } from '$lib/types/api';

import { ApiError, current_user, request } from '$lib/modules/api.svelte';
import { error } from '@sveltejs/kit';

export const load = (async ({ parent, fetch, params }) => {
	try {
		const { user: self } = await parent();

		if (params.username === self?.username) {
			// There's a minuscule chance this line becomes racy...
			// Funny
			return { user: (await current_user(true, fetch)) as User, owner: true };
		}

		const user = await request<User>(
			`/api/users/${params.username}`,
			{ type: 'user' },
			undefined,
			fetch
		);

		return { user, owner: false };
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status, e.message);
		}

		error(500);
	}
}) satisfies LayoutLoad;
