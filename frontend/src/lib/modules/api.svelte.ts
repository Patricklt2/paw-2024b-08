import type { User, ResourceLink, Resources } from '$lib/types/api';

import { base } from '$app/paths';
import { browser } from '$app/environment';
import { PUBLIC_API_ORIGIN } from '$env/static/public';

let token = $state(browser ? localStorage.token : null);
let username = $state(browser ? localStorage.username : null);

export class ApiError extends Error {
	constructor(readonly status: number) {
		super(`API request failed with status ${status}`);
	}
}

/**
 * Send a request to the API
 *
 * @param path The path to the endpoint
 * @param options The fetch options
 * @param fetch The fetch function to use
 * @returns The fetch response
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function send(path: string, options?: RequestInit, fetch = window.fetch) {
	let url;
	try {
		// Check if the path is a valid URL
		url = new URL(path);
	} catch (e) {
		if (!(e instanceof TypeError)) throw e;
		// Assume it's a relative path (/api/v1/...)
		url = new URL(base + path, PUBLIC_API_ORIGIN);
	}

	const response = await fetch(url, options);

	if (!response.ok) {
		throw new ApiError(response.status);
	}

	return response;
}

/**
 * Send an authorized request to the API
 *
 * @param path The path to the endpoint
 * @param options The fetch options
 * @param fetch The fetch function to use
 * @returns The fetch response
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
send.auth = async function (path: string, options?: RequestInit, fetch = window.fetch) {
	return send(
		path,
		{
			...options,
			headers: {
				...options?.headers,
				Authorization: `Bearer ${token}`
			}
		},
		fetch
	);
};

/**
 * Enable authorized requests to the API
 *
 * @param form The data to send to the API.
 * If undefined, it will attempt a token refresh.
 * 			   - username: string
 * 			   - password: string
 * @param fetch The fetch function to use
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function login(form?: FormData, fetch = window.fetch): Promise<void> {
	const response = await send(
		'/api/v1/login',
		{
			method: 'POST',
			headers: {
				Authorization: form
					? `Basic ${btoa(`${form.get('username')}:${form.get('password')}`)}`
					: `Bearer ${token}`
			}
		},
		fetch
	);

	const usr = form?.get('username');
	if (typeof usr === 'string') {
		username = usr;
		localStorage.username = username;
	}

	token = await response.text();
	localStorage.token = token;
}

/**
 * Disable authorized requests to the API
 */
export async function logout() {
	token = null;
	username = null;

	if (browser) {
		localStorage.removeItem('token');
		localStorage.removeItem('username');
	}
}

/**
 * Request a resource from the API, or becomes a hanging promise if `null`
 *
 * The hanging promise is intended for cascade loading, so the UI can
 * display a loading indicator until the resource is available.
 *
 * @param path The path to the resource, null for a hanging promise
 * @param fetch The fetch function to use
 * @returns The resource from the API
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function request<Resource = unknown>(path: ResourceLink | null, fetch = window.fetch) {
	if (path === null) return new Promise<Resource>(() => {});

	const response = await send(path, undefined, fetch);
	return response.json() as Promise<Resource>;
}

/**
 * Request an authorized resource from the API, or becomes a hanging promise if `null`
 *
 * The hanging promise is intended for cascade loading, so the UI can
 * display a loading indicator until the resource is available.
 *
 * @param path The path to the resource, null for a hanging promise
 * @param fetch The fetch function to use
 * @returns The resource from the API
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
request.auth = async function <Resource = unknown>(
	path: ResourceLink | null,
	fetch = window.fetch
) {
	if (path === null) return new Promise<Resource>(() => {});

	const response = await send.auth(path, undefined, fetch);
	return response.json() as Promise<Resource>;
};

/**
 * Create a resource on the API (POST with Authorization)
 *
 * @param type The type of resource to create
 * @param payload The data to send to the API
 * @param fetch The fetch function to use
 * @returns The location of the created resource
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function create(type: Resources, payload: FormData, fetch = window.fetch) {
	const response = await send.auth(
		`/api/v1/${type}`,
		{
			method: 'POST',
			body: payload
		},
		fetch
	);

	return response.headers.get('Location');
}

/**
 * Retrieve the current user data, or null if not logged in
 *
 * @param fetch The fetch function to use
 * @returns The current user data
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function current_user(fetch = window.fetch) {
	if (!username) return null;
	return request<User>(`/api/v1/users/${username}`, fetch);
}
