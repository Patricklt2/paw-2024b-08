import type { PageLoad } from './$types';
import type { Answer, Thread } from '$lib/types/api';

import { error, redirect } from '@sveltejs/kit';
import { ApiError, request } from '$lib/modules/api.svelte';
import { resolve } from '$app/paths';

export const load = (async ({ fetch, params }) => {
	let id: number;
	try {
		const answer = await request<Answer>({ type: 'answer', params }, undefined, fetch);

		const thread = await request<Thread>(
			{ type: 'thread', link: answer.links.parent },
			undefined,
			fetch
		);

		id = thread.id;
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status);
		}

		error(500);
	}

	redirect(303, resolve(`/thread/${id}?focus=${params.id}`));
}) satisfies PageLoad;
