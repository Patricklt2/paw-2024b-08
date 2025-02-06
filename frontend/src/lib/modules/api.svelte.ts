import type { ResourceLink } from '$lib/types/api';

import { base } from '$app/paths';

/**
 * Request a resource from the API, or becomes a hanging promise if `null`
 *
 * The hanging promise is intended for cascade loading, so the UI can
 * display a loading indicator until the resource is available.
 *
 * @param path The path to the resource, null for a hanging promise
 * @returns The resource from the API
 * @throws The HTTP status code if the request fails
 */
export async function request<Resource = unknown>(path: ResourceLink | null) {
	if (path === null) return new Promise<Resource>(() => {});

	const response = await fetch(base + path);

	if (!response.ok) {
		throw response.status;
	}

	return response.json() as Promise<Resource>;
}
