import type { User, ResourceLink, Resources } from '$lib/types/api';

import { base } from '$app/paths';
import { page } from '$app/state';

let token = $state(localStorage?.token ?? null);
let username = $state(localStorage?.username ?? null);

/**
 * Send a request to the API
 *
 * @param path The path to the endpoint
 * @param options The fetch options
 * @returns The fetch response
 * @throws The HTTP status code if the request fails
 */
export async function send(path: string, options?: RequestInit) {
	let url;
	try {
		// Check if the path is a valid URL
		url = new URL(path);
	} catch (e) {
		if (!(e instanceof TypeError)) throw e;
		// Assume it's a relative path (/api/v1/...)
		url = new URL(base + path, page.url);
	}

	const response = await fetch(url, options);

	if (!response.ok) {
		throw response.status;
	}

	return response;
}

/**
 * Send an authorized request to the API
 *
 * @param path The path to the endpoint
 * @param options The fetch options
 * @returns The fetch response
 * @throws The HTTP status code if the request fails
 */
send.auth = async function (path: string, options?: RequestInit) {
	return send(path, {
		...options,
		headers: {
			...options?.headers,
			Authorization: `Bearer ${token}`
		}
	});
};

/**
 * Enable authorized requests to the API
 *
 * @param form The data to send to the API.
 * If undefined, it will attempt a token refresh.
 * 			   - username: string
 * 			   - password: string
 * @throws The HTTP status code if the request fails
 */
export async function login(form?: FormData) {
	const response = await send('/api/v1/login', {
		method: 'POST',
		body: form
	});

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
	localStorage.removeItem('token');
	localStorage.removeItem('username');
}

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

	const response = await send(path);
	return response.json() as Promise<Resource>;
}

/**
 * Request an authorized resource from the API, or becomes a hanging promise if `null`
 *
 * The hanging promise is intended for cascade loading, so the UI can
 * display a loading indicator until the resource is available.
 *
 * @param path The path to the resource, null for a hanging promise
 * @returns The resource from the API
 * @throws The HTTP status code if the request fails
 */
request.auth = async function <Resource = unknown>(path: ResourceLink | null) {
	if (path === null) return new Promise<Resource>(() => {});

	const response = await send.auth(path);
	return response.json() as Promise<Resource>;
};

/**
 * Create a resource on the API (POST with Authorization)
 *
 * @param type The type of resource to create
 * @param payload The data to send to the API
 * @returns The location of the created resource
 * @throws The HTTP status code if the request fails
 */
export async function create(type: Resources, payload: FormData) {
	const response = await send.auth(`/api/v1/${type}`, {
		method: 'POST',
		body: payload
	});

	return response.headers.get('Location');
}

/**
 * Retrieve the current user data, or null if not logged in
 *
 * @returns The current user data
 */
export async function current_user() {
	if (!username) return null;
	return request<User>(`/api/v1/users/${username}`);
}
