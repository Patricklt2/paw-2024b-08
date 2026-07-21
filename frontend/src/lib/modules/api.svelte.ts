import type { Paginated, ResourceLink, Roles, Root, Session, User } from '$lib/types/api';

import { resolve } from '$app/paths';
import { browser } from '$app/environment';
import { refreshAll } from '$app/navigation';
import { PUBLIC_API_ORIGIN } from '$env/static/public';
import { SvelteDate, SvelteURL } from 'svelte/reactivity';

import { parseTemplate, type Template } from 'url-template';
import LinkHeader from 'http-link-header';
import { jwtDecode } from 'jwt-decode';

type TemplateParams = Parameters<Template['expand']>[0];

let account = $state({
	session: browser ? (localStorage.session as string) : null,
	refresh: browser ? (localStorage.refresh as string) : null,
	link: browser ? (localStorage.user_link as ResourceLink<'users'>) : null
});

const token_data = $derived(
	account.session ? jwtDecode<{ roles?: Roles[] }>(account.session) : null
);

let expiration = $state(null) as Date | null;

const { links: Catalog } = await catalogize();

export class ApiError extends Error {
	constructor(
		readonly response: Response,
		/**
		 * @deprecated Prefer reading from the response object directly
		 */
		readonly status: number
	) {
		super(`API request failed with status ${response.status}`);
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
		item: 'application/vnd.tag+json',
		list: 'application/vnd.tag.list+json',
		meta: null
	},
	image: {
		item: 'image/*',
		list: null,
		meta: null
	}
} as const;

/**
 * Send a request to the API
 *
 * @note If path is a string, it will treat it as an UriTemplate
 *
 * @param path The path to the endpoint
 * @param options The fetch options
 * @param fetch The fetch function to use
 * @returns The fetch response
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function send(
	path: string | URL,
	params?: TemplateParams | null,
	options?: RequestInit,
	fetch = window.fetch
) {
	let url;
	if (path instanceof URL) {
		url = path;
	} else {
		const template = parseTemplate(path);
		path = template.expand(params ?? {});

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
		throw new ApiError(response, response.status);
	}

	try {
		setSession(getSession(response));
		console.log('Session data detected');
	} catch {
		console.log('No session data detected');
	}

	return response;
}

/**
 * Send an authorized request to the API
 *
 * @note If path is a string, it will treat it as an UriTemplate
 *
 * @note If revalidation is deemed necessary, it will attempt to refresh the token
 *
 * @param path The path to the endpoint
 * @param params The uri template params
 * @param options The fetch options
 * @param fetch The fetch function to use
 * @returns The fetch response
 * @throws TypeError if the path is not a valid URL
 * @throws TypeError if failed to fetch the current_user to populate the template
 * @throws An {@link ApiError} if the request fails
 */
send.auth = async function (
	path: string | URL,
	params?: TemplateParams | null,
	options?: RequestInit,
	fetch = window.fetch
) {
	return send(
		path,
		params,
		{
			...options,
			headers: {
				...options?.headers,
				...handle_expired(),
				Authorization: `Bearer ${account.session}`
			}
		},
		fetch
	);
};

async function catalogize(): Promise<Root> {
	const response = await send('/api/', { headers: { Accept: 'application/vnd.root+json' } });
	return response.json();
}

/**
 * Enable authorized requests to the API
 *
 * @param form The data to send to the API.
 * 			   - email: string
 * 			   - password: string
 * @param fetch The fetch function to use
 * @throws TypeError if the form data is invalid
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails, logging out the user if the status is 401
 */
export async function login(form: FormData, fetch = window.fetch): Promise<void> {
	const email = form.get('email');
	const pass = form.get('password');

	if (typeof email !== 'string' || typeof pass !== 'string') {
		throw new TypeError('Invalid form data');
	}

	let res: Response;
	try {
		// IMPORTANT! Never use send.auth here, as the user isn't logged in yet
		res = await send(
			'/api/',
			null,
			{
				method: 'HEAD',
				cache: 'no-cache', // Prevent cache hits
				credentials: import.meta.env.DEV ? 'include' : undefined, // Allow logins via CORS on dev
				headers: {
					Authorization:
						'Basic ' + btoa(String.fromCharCode(...new TextEncoder().encode(`${email}:${pass}`)))
				}
			},
			fetch
		);
	} catch (error) {
		if (!(error instanceof ApiError) || error.response.status !== 401) {
			throw error;
		}

		try {
			// If login headers were provided anyways, use them.
			// Most probably this was caused by a blocked user login.
			getSession(error.response);
			res = error.response;
		} catch {
			await logout();
			throw error;
		}
	}

	// user_link is null on first login, this is the best we can do with the current info
	setSession(getSession(res));
}

/**
 * Disable authorized requests to the API
 */
export async function logout() {
	account.link = null;
	account.session = null;
	account.refresh = null;
	expiration = null;

	if (browser) {
		localStorage.removeItem('user_link');
		localStorage.removeItem('session');
		localStorage.removeItem('refresh');

		await refreshAll();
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
export async function register(body: FormData, fetch = window.fetch) {
	const response = await send(
		Catalog.user,
		undefined,
		{
			method: 'POST',
			headers: {
				Accept: ContentTypes.user.item
			},
			body
		},
		fetch
	);

	return [await response.json(), response.headers.get('Location')] as [User, ResourceLink<'users'>];
}

export async function verify(user: string, token: string, fetch = window.fetch) {
	const response = await send(
		// Don't use user_link here, always read from the url params
		// Ensures data consistency and prevents edge case scenarios
		'/api/',
		undefined,
		{
			method: 'HEAD',
			cache: 'no-cache', // Prevent cache hits
			credentials: import.meta.env.DEV ? 'include' : undefined, // Allow logins via CORS on dev
			headers: {
				// https://datatracker.ietf.org/doc/html/rfc9577
				Authorization: `PrivateToken ${token}`,
				'X-Username': user
			}
		},
		fetch
	);

	setSession(getSession(response));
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

	const refresh = response.headers.get('X-Refresh-Token') ?? account.refresh;
	if (!refresh) {
		throw new TypeError('Missing refresh token');
	}

	const link = response.headers.get('X-User-Link') as ResourceLink<'users'> | null;
	if (!link) {
		throw new TypeError('Missing refresh token');
	}

	return { session, refresh, link };
}

/**
 * Sets a user's session
 *
 * @param data The session data
 * @param link The user's resource link
 */
export function setSession(data: Session) {
	account = data;

	expiration = new SvelteDate(new SvelteDate().getTime() + 2 * 60 * 1000);

	if (browser) {
		localStorage.user_link = account.link;
		localStorage.session = account.session;
		localStorage.refresh = account.refresh;
	}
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
			prev: prev ? prev : undefined,
			next: next ? next : undefined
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
 * @param content The content type of the resource to create, null for a hanging promise
 * @param content.type The content type of the resource, used to get the link from the catalog
 * @param content.subtype The content subtype of the resource, defaults to 'item'
 * @param content.params The content params to populate the template, if needed
 * @param content.link The link to request, bypassing the catalog and template expansion
 * @param options The fetch options
 * @param fetch The fetch function to use
 * @returns The resource from the API
 * @throws TypeError if the content type is invalid
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function request<Resource = unknown>(
	content: {
		type: keyof typeof ContentTypes;
		subtype?: keyof (typeof ContentTypes)[keyof typeof ContentTypes];
		params?: TemplateParams;
		link?: ResourceLink | string;
	} | null = null,
	options?: RequestInit,
	fetch = window.fetch
) {
	if (content === null) return new Promise<Resource>(() => {});

	content.subtype ??= 'item';
	content.link ??= Catalog[content.type];

	const Accept = ContentTypes[content.type][content.subtype];
	if (!Accept) {
		throw new TypeError(`Invalid content type: ${content?.type} ${content?.subtype}`);
	}

	const response = await send(
		content.link,
		content.params,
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
	content: {
		type: keyof typeof ContentTypes;
		subtype?: keyof (typeof ContentTypes)[keyof typeof ContentTypes];
		params?: TemplateParams;
		link?: ResourceLink | string;
	} | null = null,
	options?: RequestInit,
	fetch = window.fetch
) {
	if (content === null) return new Promise<Resource>(() => {});

	content.subtype ??= 'item';
	content.link ??= Catalog[content.type];

	const Accept = ContentTypes[content.type][content.subtype ?? 'item'];
	if (!Accept) {
		throw new TypeError(`Invalid content type: ${content?.type} ${content?.subtype ?? 'item'}`);
	}

	const response = await send.auth(
		content.link,
		content.params,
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
 * @param fetch The fetch function to use
 * @returns The response and location of the created resource
 * @throws TypeError if the content type is invalid
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function create<R>(
	resource:
		| keyof typeof ContentTypes
		| {
				type: keyof typeof ContentTypes;
				params: TemplateParams;
		  },
	payload: FormData,
	fetch = window.fetch
) {
	const type = typeof resource === 'string' ? resource : resource.type;
	const params = typeof resource === 'string' ? {} : resource.params;

	const Accept = ContentTypes[type]['item'];
	if (!Accept) {
		throw new TypeError(`Invalid content type: ${resource} item`);
	}

	const response = await send.auth(
		Catalog[type],
		{ ...params, ...(await current_user()) },
		{
			method: 'POST',
			body: payload,
			headers: { Accept }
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
		const [, url] = await create('image', payload);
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
 * @returns The location of the updated resource
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function put(resource: ResourceLink | URL, fetch = window.fetch) {
	const response = await send.auth(resource, await current_user(), { method: 'PUT' }, fetch);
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
		await current_user(),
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
	await send.auth(resource, await current_user(), { method: 'DELETE' }, fetch);
}

/**
 * Check if a resource is available for the current user (HEAD with Authorization)
 *
 * @param resource The path to the resource to check, null for a hanging promise
 * @param fetch The fetch function to use
 * @returns True if the resource exists for the current user, false otherwise
 * @throws TypeError if the path is not a valid URL
 * @throws An {@link ApiError} if the request fails
 */
export async function exists(resource: ResourceLink | URL | null, fetch = window.fetch) {
	if (resource === null) return new Promise<boolean>(() => {});

	try {
		await send.auth(resource, await current_user(), { method: 'HEAD' }, fetch);
		return true;
	} catch (e) {
		if (e instanceof ApiError && e.response.status === 404) return false;
		throw e;
	}
}

/**
 * Get the current user data, or null if not logged in.
 * If revalidate, the resource is force-fetched with cache busting.
 *
 * @param revalidate Wether to force a resource update
 * @param fetch The fetch function to use
 * @returns The current user data, null if not logged in
 * @throws TypeError if the path is not a valid URL
 * @throws TypeError if the token is not a valid JWT
 * @throws An {@link ApiError} if the request fails
 */
export async function current_user(revalidate = false, fetch = window.fetch) {
	if (!is_logged()) return null;

	// Avoid using request.auth, so blocked users can still log in
	const user = await request<User>(
		{ type: 'user', link: account.link! },
		{ cache: revalidate ? 'no-cache' : undefined },
		fetch
	);

	if (!token_data?.roles) {
		throw new TypeError('Token does not contain roles, invalid state');
	}

	return {
		...user,
		roles: token_data.roles
	};
}

/**
 * Check if the user is logged in
 *
 * @returns If the user is correctly logged in
 */
export function is_logged(): boolean {
	// Check all the account details are not null
	const values = Object.values(account);
	return values.length === 3 && values.every((e) => !!e);
}

function handle_expired() {
	return (!expiration || expiration < new Date()) && account.refresh
		? { 'X-Refresh-Token': `Bearer ${account.refresh}` }
		: undefined;
}
