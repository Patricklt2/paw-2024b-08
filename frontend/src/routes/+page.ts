import type { Paginated } from '$lib/types/api';
import type { PageLoad } from './$types';

import { request } from '$lib/modules/api.svelte';

export const load = (async ({ fetch }) => {
	const threads = request<Paginated<'threads'>>('/api/v1/threads/', fetch);

	return {
		threads
	};
}) satisfies PageLoad;
