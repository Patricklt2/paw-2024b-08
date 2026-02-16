import type { Paginated, ResourceLink, Resources, Roles, Session, User } from '$lib/types/api';

import { resolve } from '$app/paths';
import { browser } from '$app/environment';
import { PUBLIC_API_ORIGIN } from '$env/static/public';
import { SvelteDate, SvelteURL } from 'svelte/reactivity';

import LinkHeader from 'http-link-header';
import { jwtDecode } from 'jwt-decode';

let user_link = $state(browser ? (localStorage.user_link as ResourceLink<'users'>) : null);

let tokens = $state({
	session: browser ? (localStorage.session as string) : null,
	refresh: browser ? (localStorage.refresh as string) : null
});

let expiration = $state(null) as Date | null;

export class ApiError extends Error {
	constructor(readonly status: number) {
		super(`API request failed with status ${status}`);
	}
}

export const ContentTypes = {
	thread: {
		item: 'application/vnd.thread+json',
		list: 'application/vnd.thread.list+json',
		meta: 'application/vnd.thread.meta+json'
	},
	answer: {
		item: 'application/vnd.answer+json',
		list: 'application/vnd.answer.list+json',
		meta: 'application/vnd.answer.meta+json'
	},
	article: {
		item: 'application/vnd.article+json',
		list: 'application/vnd.article.list+json',
		meta: null
	},
	user: {
		item: 'application/vnd.user+json',
		list: 'application/vnd.user.list+json',
		meta: null
	},
	community: {
		item: 'application/vnd.community+json',
		list: 'application/vnd.community.list+json',
		meta: 'application/vnd.community.meta+json'
	},
	report: {
		item: 'application/vnd.report+json',
		list: 'application/vnd.report.list+json',
		meta: null
	},
	tag: {
		item: null,
		list: 'application/vnd.tag.list+json',
		meta: null
	}
} as const;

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
export async function send(path: string | URL, options?: RequestInit, fetch = window.fetch) {
	let url;
	if (path instanceof URL) {
		url = path;
	} else {
		try {
			// Check if the path is a valid URL
			url = new SvelteURL(path);
		} catch (e) {
			if (!(e instanceof TypeError)) throw e;
			// Assume it's a relative path (/api/...)
			url = new SvelteURL(resolve(path as `/${string}`), PUBLIC_API_ORIGIN);
		}
	}

	console.log('API request:', url.href, options);
	const response = await fetch(url, options);

	if (!response.ok) {
		console.error(response);
		throw new ApiError(response.status);
	}

	return response;
}

/**
 * Send an authorized request to the API
 *
 * @note If revalidation is deemed necessary, it will attempt to refresh the token
 *
 * @param path The path to the endpoint
 * @param options The fetch options
 * @param fetch The fetch function to use
 * @returns The fetch response
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
send.auth = async function (path: string | URL, options?: RequestInit, fetch = window.fetch) {
	await checkSession(fetch);

	return send(
		path,
		{
			...options,
			headers: {
				...options?.headers,
				Authorization: `Bearer ${tokens.session}`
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
 * 			   - email: string
 * 			   - password: string
 * @param fetch The fetch function to use
 * @throws TypeError if the form data is invalid
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails, logging out the user if the status is 401
 */
export async function login(form?: FormData, fetch = window.fetch) {
	let email: string = '';
	let pass: string = '';

	if (form) {
		const e = form.get('email');
		const p = form.get('password');

		if (typeof e !== 'string' || typeof p !== 'string') {
			throw new TypeError('Invalid form data');
		}

		email = e;
		pass = p;
	} else console.warn('Refreshing');

	try {
		// IMPORTANT! Never use send.auth here, as it will cause an infinite loop on revalidation
		const res = await send(
			'/api/threads/?limit=1',
			{
				method: 'GET',
				headers: {
					Authorization: form
						? 'Basic ' + btoa(String.fromCharCode(...new TextEncoder().encode(`${email}:${pass}`)))
						: `Bearer ${tokens.session}`,
					'X-Refresh-Token': form ? '' : `Bearer ${tokens.refresh}`
				}
			},
			fetch
		);

		setSession(getSession(res));
		return current_user(true, fetch);
	} catch (error) {
		if (error instanceof ApiError && error.status === 401) {
			await logout();
		}

		throw error;
	}
}

/**
 * Disable authorized requests to the API
 */
export async function logout() {
	user_link = null;
	tokens.session = null;
	tokens.refresh = null;
	expiration = null;

	if (browser) {
		localStorage.removeItem('user_link');
		localStorage.removeItem('session');
		localStorage.removeItem('refresh');
	}
}

/**
 * Register a new user on the API (POST _without_ Authorization)
 *
 * @param body The user data to send to the API
 * @param fetch The fetch function to use
 * @returns The response and location of the created user
 * @throws An {@link ApiError} if the request fails
 */
export async function register<R>(body: FormData, fetch = window.fetch) {
	const response = await send(
		'/api/users',
		{
			method: 'POST',
			headers: {
				Accept: ContentTypes.user.item
			},
			body
		},
		fetch
	);

	user_link = response.headers.get('Location') as ResourceLink<'users'>;
	localStorage.user_link = user_link;

	return [await response.json(), user_link] as [R, ResourceLink];
}

export async function verify(user: string, token: string, fetch = window.fetch) {
	const body = new FormData();
	body.append('token', token);

	const response = await send(
		// Don't use user_link here, always read from the url params
		// Ensures data consistency and prevents edge case scenarios
		`/api/users/${user}`,
		{
			method: 'POST',
			body
		},
		fetch
	);

	user_link = response.headers.get('Location') as ResourceLink<'users'>;
	localStorage.user_link = user_link;

	setSession(getSession(response));
	await current_user(true, fetch);
}

/**
 * Get session data from an authenticated response
 *
 * @param response The authenticated response with session data
 * @returns The structured session data
 */
export function getSession(response: Response): Session {
	const session = response.headers.get('X-Session-Token');
	if (!session) {
		throw new TypeError('Missing session token');
	}

	const refresh = response.headers.get('X-Refresh-Token') ?? tokens.refresh;
	if (!refresh) {
		throw new TypeError('Missing refresh token');
	}

	return { session, refresh };
}

/**
 * Check for expired session tokens, and refresh if possible
 *
 * @param fetch The fetch function to use
 * @returns The refreshed user data, null if no refresh happened
 * @throws An {@link ApiError} if the request fails, logging out the user if the status is 401
 */
export async function checkSession(fetch = window.fetch) {
	if (!expiration || expiration < new SvelteDate()) {
		return login(undefined, fetch);
	}

	return null;
}

export function setSession(data: Session) {
	tokens = data;
	localStorage.session = tokens.session;
	localStorage.refresh = tokens.refresh;
	expiration = new SvelteDate(new SvelteDate().getTime() + 2 * 60 * 1000);
}

/**
 * Add `_links.prev` and `_links.next` to the response data if the response is an Array
 *
 * @param response The fetch response to parse
 * @returns The response data with `_links.prev` and `_links.next` added if available
 */
async function parsed(response: Awaited<ReturnType<typeof send>>) {
	const results = await response.json();
	if (!Array.isArray(results)) return results;

	const links = LinkHeader.parse(response.headers.get('Link') ?? '');
	console.log('API links:', links.rel('next'));

	const prev = links.rel('prev')[0]?.uri;
	const next = links.rel('next')[0]?.uri;

	return {
		results,
		_links: {
			prev: prev ? new SvelteURL(prev) : undefined,
			next: next ? new SvelteURL(next) : undefined
		}
	} as Paginated<unknown>;
}

/**
 * Request a resource from the API, or becomes a hanging promise if `null`
 *
 * The hanging promise is intended for cascade loading, so the UI can
 * display a loading skeleton until the resource is available.
 *
 * If the resource has a `Link` header, it will be parsed and added to the
 * response as `_links.prev` and `_links.next`.
 *
 * @param path The path to the resource, null for a hanging promise
 * @param content The content type of the resource to create, null for a hanging promise
 * @param content.type The content type of the resource
 * @param content.subtype The content subtype of the resource, defaults to 'item'
 * @param options The fetch options
 * @param fetch The fetch function to use
 * @returns The resource from the API
 * @throws TypeError if the content type is invalid
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function request<Resource = unknown>(
	path: ResourceLink | URL | null,
	content: {
		type: keyof typeof ContentTypes;
		subtype?: keyof (typeof ContentTypes)[keyof typeof ContentTypes];
	} | null = null,
	options?: RequestInit,
	fetch = window.fetch
) {
	if (path === null) return new Promise<Resource>(() => {});

	if (!content) {
		throw new TypeError('Content type is required');
	}

	const Accept = ContentTypes[content.type][content.subtype ?? 'item'];
	if (!Accept) {
		throw new TypeError(`Invalid content type: ${content?.type} ${content?.subtype ?? 'item'}`);
	}

	const response = await send(
		path,
		{ ...options, headers: { ...options?.headers, Accept } },
		fetch
	);

	return parsed(response) as Promise<Resource>;
}

/**
 * Request an authorized resource from the API, or becomes a hanging promise if `null`
 *
 * The hanging promise is intended for cascade loading, so the UI can
 * display a loading skeleton until the resource is available.
 *
 * If the resource has a `Link` header, it will be parsed and added to the
 * response as `_links.prev` and `_links.next`.
 *
 * @param path The path to the resource, null for a hanging promise
 * @param content The content type of the resource to create, null for a hanging promise
 * @param content.type The content type of the resource
 * @param content.subtype The content subtype of the resource, defaults to 'item'
 * @param options The fetch options
 * @param fetch The fetch function to use
 * @returns The resource from the API
 * @throws TypeError if the content type is invalid
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
request.auth = async function <Resource = unknown>(
	path: ResourceLink | URL | null,
	content: {
		type: keyof typeof ContentTypes;
		subtype?: keyof (typeof ContentTypes)[keyof typeof ContentTypes];
	} | null = null,
	options?: RequestInit,
	fetch = window.fetch
) {
	if (path === null) return new Promise<Resource>(() => {});

	if (!content) {
		throw new TypeError('Content type is required');
	}

	const Accept = ContentTypes[content.type][content.subtype ?? 'item'];
	if (!Accept) {
		throw new TypeError(`Invalid content type: ${content?.type} ${content?.subtype ?? 'item'}`);
	}

	const response = await send.auth(
		path,
		{ ...options, headers: { ...options?.headers, Accept } },
		fetch
	);

	return parsed(response) as Promise<Resource>;
};

/**
 * Create a resource on the API (POST with Authorization)
 *
 * @param resource The type of resource to create
 * @param payload The data to send to the API
 * @param type The content type of the resource to create, or null if not applicable
 * @param fetch The fetch function to use
 * @returns The response and location of the created resource
 * @throws TypeError if the content type is invalid
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function create<R>(
	resource: Resources,
	payload: FormData,
	type: keyof typeof ContentTypes | null,
	fetch = window.fetch
) {
	let Accept: string | null = null;
	if (type && !(Accept = ContentTypes[type]['item'])) {
		throw new TypeError(`Invalid content type: ${type} item`);
	}

	const response = await send.auth(
		`/api/${resource}`,
		{
			method: 'POST',
			body: payload,
			// Cheesy
			headers: Accept ? { Accept } : undefined
		},
		fetch
	);

	return [
		response.headers.get('Content-Length') !== '0' ? await response.json() : null,
		response.headers.get('Location')!
	] as [R, ResourceLink]; // TODO: handle null response
}

/**
 * Upload an image to the API (POST with Authorization)
 *
 * @param file The image to upload
 * @returns The location of the uploaded resource, null on error
 */
export async function upload(file: File) {
	const payload = new FormData();
	payload.append('image', file);

	try {
		const [, url] = await create('images', payload, null);
		return url;
	} catch (e) {
		console.error('Ups', e);
		return null;
	}
}

/**
 * Create a resource on the API (PUT with Authorization)
 *
 * @param resource The path to the resource to PUT
 * @param fetch The fetch function to use
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 * @returns The location of the updated resource
 */
export async function put(resource: ResourceLink | URL, fetch = window.fetch) {
	const response = await send.auth(resource, { method: 'PUT' }, fetch);
	return response.headers.get('Location');
}

/**
 * Update a resource on the API (PATCH with Authorization)
 *
 * @param resource The path to the resource to PATCH
 * @param payload The data to send to the API
 * @param fetch The fetch function to use
 */
export async function patch(
	resource: ResourceLink | URL,
	payload?: FormData,
	fetch = window.fetch
) {
	await send.auth(
		resource,
		{
			method: 'PATCH',
			body: payload
		},
		fetch
	);
}

/**
 * Delete a resource on the API (DELETE with Authorization)
 *
 * @param resource The path to the resource to DELETE
 * @param fetch The fetch function to use
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function del(resource: ResourceLink | URL, fetch = window.fetch) {
	await send.auth(resource, { method: 'DELETE' }, fetch);
}

/**
 * Check if a resource is available for the current user
 *
 * @param resource The path to the resource to check, null for a hanging promise
 * @param fetch The fetch function to use
 * @returns True if the resource exists for the current user, false otherwise
 */
export async function exists(resource: ResourceLink | URL | null, fetch = window.fetch) {
	if (resource === null) return new Promise<boolean>(() => {});

	try {
		await send.auth(resource, undefined, fetch);
		return true;
	} catch (e) {
		if (e instanceof ApiError && e.status === 404) return false;
		throw e;
	}
}

/**
 * Get the current user data, or null if not logged in.
 * If revalidate, the resource is force-fetched with cache busting.
 *
 * @param revalidate Wether to force a resource update
 * @param fetch The fetch function to use
 * @returns The current user data
 * @throws TypeError if the path is not a valid URL
 * @throws TypeError if the token is not a valid JWT
 * @throws An {@link ApiError} if the request fails
 */
export async function current_user(
	revalidate = false,
	fetch = window.fetch
): Promise<(User & { roles: Roles[] }) | null> {
	if (!tokens.session || !user_link) return null;

	// Doing a session check triggers a current_user update,
	// so it would be dumb not to take advantage of the
	// already fetched data
	const refreshed = await checkSession(fetch);
	if (refreshed) return refreshed;

	const { roles } = jwtDecode<{ roles?: Roles[] }>(tokens.session);

	if (!roles) {
		throw new TypeError('Token does not contain roles, invalid state');
	}

	const user = await request<User>(
		user_link,
		{ type: 'user' },
		revalidate ? { headers: { 'Cache-Control': 'no-cache, max-age=0' } } : undefined,
		fetch
	);

	// user_link will be updated on the next Svelte tick
	// Thanks $derived!
	if (browser) localStorage.user_link = user.links.self;

	return {
		...user,
		roles
	};
}
