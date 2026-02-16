import type { PageLoad } from './$types';
import type { Answer, Thread } from '$lib/types/api';

import { error, redirect } from '@sveltejs/kit';
import { ApiError, request } from '$lib/modules/api.svelte';
import { base } from '$app/paths';

export const load = (async ({ fetch, params }) => {
	let id: number;
	try {
		const answer = await request<Answer>(
			`/api/answers/${params.id}`,
			{ type: 'answer' },
			undefined,
			fetch
		);

		const thread = await request<Thread>(answer.links.parent, { type: 'thread' }, undefined, fetch);

		id = thread.id;
	} catch (e) {
		if (e instanceof ApiError) {
			error(e.status);
		}

		error(500);
	}

	redirect(303, `${base}/thread/${id}?focus=${params.id}`);
}) satisfies PageLoad;
