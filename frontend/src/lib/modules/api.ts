import type { ResourceLink } from '$lib/types/api';

import { base } from '$app/paths';

export async function request<Resource = unknown>(path: ResourceLink) {
	return (await fetch(base + path)).json() as Promise<Resource>;
}
