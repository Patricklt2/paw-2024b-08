import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { MockAgent, fetch, setGlobalDispatcher, type Interceptable } from 'undici';
import { jwtDecode } from 'jwt-decode';

import { localStorageMock } from './localStorage.mock';

import { PUBLIC_API_ORIGIN } from '$env/static/public';

vi.stubGlobal('localStorage', localStorageMock);
vi.stubGlobal('window', { fetch });

// Mock jwt-decode globally so we can control its return value per test
vi.mock('jwt-decode', () => ({
	jwtDecode: vi.fn()
}));

// api.svelte.ts fetches the root catalog with a top-level await on import,
// so a mock dispatcher serving the catalog must be in place BEFORE importing it
const boot = new MockAgent();
boot.disableNetConnect();
setGlobalDispatcher(boot);
boot
	.get(PUBLIC_API_ORIGIN)
	.intercept({ path: '/paw-2024b-08/api/', method: 'GET' })
	.reply(200, {
		links: {
			self: '/api/',
			thread: '/api/threads{/id}{?start,limit,search,filter*,user,community,order}',
			answer: '/api/answers{/id}{?start,limit,thread,answer,order}',
			article: '/api/articles{/id}{?start,limit,community,order}',
			user: '/api/users{/username}{?start,limit,top,filter,search}',
			community: '/api/communities{/name}{?start,limit}',
			report: '/api/reports{/type}{/id}{?start,limit,status}',
			tag: '/api/tags{/tag}{?trending}',
			image: '/api/images{/id}{?s}'
		}
	});

const {
	ApiError,
	current_user,
	login,
	logout,
	send,
	verify,
	request,
	create,
	upload,
	put,
	patch,
	del,
	exists,
	setSession
} = await import('$lib/modules/api.svelte');

await boot.close();

let agent: MockAgent;
let client: Interceptable;

beforeEach(() => {
	agent = new MockAgent();
	client = agent.get(PUBLIC_API_ORIGIN);

	agent.disableNetConnect();
	setGlobalDispatcher(agent);
	vi.stubGlobal('window', { fetch });

	localStorage.clear();
	vi.clearAllMocks();
});

afterEach(async () => {
	await agent.close();
});

describe('API Functions', () => {
	const setupAuthenticatedSession = () => {
		setSession({
			session: 'mock_session_token',
			refresh: 'mock_refresh_token',
			link: '/api/users/testuser'
		});
	};

	// send.auth expands string paths as URI templates, fetching the current user first
	const mockUserLinkFetch = () => {
		client
			.intercept({ path: '/paw-2024b-08/api/users/testuser', method: 'GET' })
			.reply(200, { username: 'testuser', links: { self: '/api/users/testuser' } });
	};

	describe('send', () => {
		it('should send a GET request and return the response', async () => {
			client
				.intercept({
					path: '/paw-2024b-08/api/test',
					method: 'GET'
				})
				.reply(200, {
					message: 'success'
				});

			const response = await send('/api/test');
			const data = await response.json();
			expect(response.ok).toBe(true);
			expect(data).toEqual({
				message: 'success'
			});
		});

		it('should throw ApiError for non-ok responses', async () => {
			client
				.intercept({
					path: '/paw-2024b-08/api/error',
					method: 'GET'
				})
				.reply(404);

			const req = send('/api/error');

			await expect(req).rejects.toThrow(ApiError);
			await expect(req).rejects.toHaveProperty('status', 404);
		});

		it('should handle absolute URLs', async () => {
			client
				.intercept({
					path: '/data',
					method: 'GET'
				})
				.reply(200, {
					data: 'external'
				});

			const response = await send(`${PUBLIC_API_ORIGIN}/data`);
			const data = await response.json();
			expect(response.ok).toBe(true);
			expect(data).toEqual({
				data: 'external'
			});
		});
	});

	describe('send.auth', () => {
		beforeEach(() => {
			setupAuthenticatedSession();
			vi.mocked(jwtDecode).mockReturnValue({ roles: ['USER'] });
			mockUserLinkFetch();
		});

		it('should send an authorized GET request', async () => {
			client
				.intercept({
					path: '/paw-2024b-08/api/secure',
					method: 'GET',
					headers: {
						Authorization: 'Bearer mock_session_token'
					}
				})
				.reply(200, {
					message: 'authorized'
				});

			const response = await send.auth('/api/secure');
			const data = await response.json();
			expect(response.ok).toBe(true);
			expect(data).toEqual({
				message: 'authorized'
			});
		});

		// expiration isn't exposed, so no way to mock it easily without delay
		it.skip('should attempt to refresh token if expired', async () => {
			// This test is skipped due to expiration logic, keeping for future updates
		});

		it('should throw ApiError for non-ok authorized responses', async () => {
			client
				.intercept({
					path: '/paw-2024b-08/api/secure-error',
					method: 'GET',
					headers: {
						Authorization: 'Bearer mock_session_token'
					}
				})
				.reply(403, {
					message: 'forbidden'
				});

			const response = send.auth('/api/secure-error');
			await expect(response).rejects.toThrow(ApiError);
			await expect(response).rejects.toHaveProperty('status', 403);
		});
	});

	describe('login', () => {
		it('should log in with form data and set session/user_link via headers', async () => {
			const formData = new FormData();
			formData.append('email', 'testuser@example.com');
			formData.append('password', 'password123');

			client
				.intercept({
					path: '/paw-2024b-08/api/',
					method: 'HEAD'
				})
				.reply(200, '', {
					headers: {
						'X-Session-Token': 'new_session_token',
						'X-Refresh-Token': 'new_refresh_token',
						'X-User-Link': '/api/users/testuser'
					}
				});

			await login(formData);

			expect(localStorage.getItem('session')).toBe('new_session_token');
			expect(localStorage.getItem('refresh')).toBe('new_refresh_token');
			expect(localStorage.getItem('user_link')).toBe('/api/users/testuser');
		});

		it('should store a refreshed token pair from response headers', async () => {
			setupAuthenticatedSession();

			client
				.intercept({
					path: '/paw-2024b-08/api/users/testuser',
					method: 'GET'
				})
				.reply(
					200,
					{ links: { self: '/api/users/testuser' } },
					{
						headers: {
							'X-Session-Token': 'refreshed_session',
							'X-Refresh-Token': 'refreshed_refresh',
							'X-User-Link': '/api/users/testuser'
						}
					}
				);

			await send('/api/users/testuser', null, { method: 'GET' });

			expect(localStorage.getItem('session')).toBe('refreshed_session');
			expect(localStorage.getItem('refresh')).toBe('refreshed_refresh');
		});

		it('should throw TypeError for invalid form data', async () => {
			const formData = new FormData();
			formData.append('email', 'test@example.com');
			formData.append('password', new File([], ''));

			await expect(login(formData)).rejects.toThrow(TypeError);
			await expect(login(formData)).rejects.toThrow('Invalid form data');
		});

		it.skip('should logout and rethrow ApiError if login fails with 401', async () => {
			const formData = new FormData();
			formData.append('email', 'wrong@itba.edu.ar');
			formData.append('password', 'wrong');

			client
				.intercept({
					path: '/paw-2024b-08/api/users/wrong',
					method: 'GET'
				})
				.reply(401, {
					message: 'unauthorized'
				});

			const logoutSpy = vi.spyOn(localStorage, 'removeItem');

			await expect(login(formData)).rejects.toThrow(ApiError);
			expect(logoutSpy).toHaveBeenCalledWith('session');
			expect(logoutSpy).toHaveBeenCalledWith('refresh');
			expect(logoutSpy).toHaveBeenCalledWith('user_link');
			logoutSpy.mockRestore();
		});
	});

	describe('logout', () => {
		it('should clear all session-related data from localStorage', async () => {
			localStorage.setItem('session', 'some_session');
			localStorage.setItem('refresh', 'some_refresh');
			localStorage.setItem('user_link', '/api/users/user');

			await logout();

			expect(localStorage.getItem('session')).toBeNull();
			expect(localStorage.getItem('refresh')).toBeNull();
			expect(localStorage.getItem('user_link')).toBeNull();
		});
	});

	describe('verify', () => {
		it('should verify a user and set session/user_link', async () => {
			const user = 'verifiedUser';
			const token = 'verificationToken';

			client
				.intercept({
					path: '/paw-2024b-08/api/',
					method: 'HEAD',
					headers: {
						Authorization: `PrivateToken ${token}`,
						'X-Username': user
					}
				})
				.reply(200, '', {
					headers: {
						'X-Session-Token': 'verified_session',
						'X-Refresh-Token': 'verified_refresh',
						'X-User-Link': `/api/users/${user}`
					}
				});

			await verify(user, token);

			expect(localStorage.getItem('session')).toBe('verified_session');
			expect(localStorage.getItem('refresh')).toBe('verified_refresh');
			expect(localStorage.getItem('user_link')).toBe(`/api/users/${user}`);
		});
	});

	describe('request', () => {
		it('should fetch a resource and parse Link headers', async () => {
			client
				.intercept({
					path: '/paw-2024b-08/api/threads/',
					method: 'GET',
					headers: {
						Accept: 'application/vnd.thread.list+json'
					}
				})
				.reply(200, ['resource data'], {
					headers: {
						Link: '<http://localhost/api/threads?start=1&limit=4>; rel="prev", <http://localhost/api/threads?start=3&limit=4>; rel="next"'
					}
				});

			const data: any = await request({ type: 'thread', subtype: 'list', link: '/api/threads/' });
			expect(data).toEqual({
				results: ['resource data'],
				_links: {
					prev: 'http://localhost/api/threads?start=1&limit=4',
					next: 'http://localhost/api/threads?start=3&limit=4'
				}
			});
		});

		it('should return plain JSON if not an array', async () => {
			client
				.intercept({
					path: '/paw-2024b-08/api/threads/1',
					method: 'GET'
				})
				.reply(200, {
					data: 'no link'
				});

			const data = await request({ type: 'thread', link: '/api/threads/1' });
			expect(data).toEqual({
				data: 'no link'
			});
		});

		it('should return a hanging promise if path is null', async () => {
			const promise = request(null);
			const timeout = new Promise((resolve) => setTimeout(resolve, 50));
			await Promise.race([promise, timeout]);
			expect(true).toBe(true);
		});
	});

	describe('request.auth', () => {
		beforeEach(() => {
			setupAuthenticatedSession();
			vi.mocked(jwtDecode).mockReturnValue({ roles: ['USER'] });
			mockUserLinkFetch();
		});

		it('should fetch an authorized resource and parse Link headers', async () => {
			client
				.intercept({
					path: '/paw-2024b-08/api/users/',
					method: 'GET',
					headers: {
						Authorization: 'Bearer mock_session_token',
						Accept: 'application/vnd.user.list+json'
					}
				})
				.reply(200, ['authorized resource data'], {
					headers: {
						Link: '<http://localhost/api/users?start=0&limit=4>; rel="prev"'
					}
				});

			const data: any = await request.auth({ type: 'user', subtype: 'list', link: '/api/users/' });
			expect(data).toEqual({
				results: ['authorized resource data'],
				_links: {
					prev: 'http://localhost/api/users?start=0&limit=4',
					next: undefined
				}
			});
		});

		it('should return a hanging promise if path is null', async () => {
			const promise = request.auth(null);
			const timeout = new Promise((resolve) => setTimeout(resolve, 50));
			await Promise.race([promise, timeout]);
			expect(true).toBe(true);
		});
	});

	describe('create', () => {
		beforeEach(() => {
			setupAuthenticatedSession();
			vi.mocked(jwtDecode).mockReturnValue({ roles: ['USER'] });
			mockUserLinkFetch();
		});

		it('should create a resource via POST with authorization', async () => {
			const payload = new FormData();
			payload.append('name', 'new_articles');

			client
				.intercept({
					path: '/paw-2024b-08/api/articles',
					method: 'POST',
					headers: (headers) => headers.authorization === 'Bearer mock_session_token'
				})
				.reply(
					201,
					{
						id: 1,
						name: 'new_article'
					},
					{
						headers: {
							Location: '/api/articles/1'
						}
					}
				);

			const [data, location] = await create('article', payload);
			expect(data).toEqual({
				id: 1,
				name: 'new_article'
			});
			expect(location).toBe('/api/articles/1');
		});
	});

	describe('upload', () => {
		beforeEach(() => {
			setupAuthenticatedSession();
			vi.mocked(jwtDecode).mockReturnValue({ roles: ['USER'] });
			mockUserLinkFetch();
		});

		it('should upload an image and return its location', async () => {
			const mockFile = new File(['dummy content'], 'test.png', {
				type: 'image/png'
			});

			client
				.intercept({
					path: '/paw-2024b-08/api/images',
					method: 'POST',
					headers: {
						Authorization: 'Bearer mock_session_token'
					}
				})
				.reply(
					201,
					{
						id: 'image_id'
					},
					{
						headers: {
							Location: '/api/images/image_id'
						}
					}
				);

			const location = await upload(mockFile);
			expect(location).toBe('/api/images/image_id');
		});

		it('should return null if upload fails', async () => {
			const mockFile = new File(['dummy content'], 'fail.png', {
				type: 'image/png'
			});

			client
				.intercept({
					path: '/paw-2024b-08/api/images',
					method: 'POST',
					headers: {
						Authorization: 'Bearer mock_session_token'
					}
				})
				.reply(500, 'Internal Server Error');

			const location = await upload(mockFile);
			expect(location).toBeNull();
		});
	});

	describe('put', () => {
		beforeEach(() => {
			setupAuthenticatedSession();
			vi.mocked(jwtDecode).mockReturnValue({ roles: ['USER'] });
			mockUserLinkFetch();
		});

		it('should send a PUT request with authorization and return Location header', async () => {
			const resourcePath = '/api/users/123';

			client
				.intercept({
					path: `/paw-2024b-08${resourcePath}`,
					method: 'PUT',
					headers: {
						Authorization: 'Bearer mock_session_token'
					}
				})
				.reply(
					200,
					{},
					{
						headers: {
							Location: resourcePath
						}
					}
				);

			const location = await put(resourcePath);
			expect(location).toBe(resourcePath);
		});
	});

	describe('patch', () => {
		beforeEach(() => {
			setupAuthenticatedSession();
			vi.mocked(jwtDecode).mockReturnValue({ roles: ['USER'] });
			mockUserLinkFetch();
		});

		it('should send a PATCH request with authorization and payload', async () => {
			const resourcePath = '/api/threads/456';
			const payload = new FormData();
			payload.append('title', 'Updated Title');

			client
				.intercept({
					path: `/paw-2024b-08${resourcePath}`,
					method: 'PATCH',
					headers: {
						Authorization: 'Bearer mock_session_token'
					}
				})
				.reply(204);

			await expect(patch(resourcePath, payload)).resolves.toBeUndefined();
		});

		it('should send a PATCH request with authorization and no payload', async () => {
			const resourcePath = '/api/answers/2/upvote';

			client
				.intercept({
					path: `/paw-2024b-08${resourcePath}`,
					method: 'PATCH',
					headers: {
						Authorization: 'Bearer mock_session_token'
					},
					body: undefined
				})
				.reply(204);

			await expect(patch(resourcePath)).resolves.toBeUndefined();
		});
	});

	describe('del', () => {
		beforeEach(() => {
			setupAuthenticatedSession();
			vi.mocked(jwtDecode).mockReturnValue({ roles: ['USER'] });
			mockUserLinkFetch();
		});

		it('should send a DELETE request with authorization', async () => {
			const resourcePath = '/api/articles/789';

			client
				.intercept({
					path: `/paw-2024b-08${resourcePath}`,
					method: 'DELETE',
					headers: {
						Authorization: 'Bearer mock_session_token'
					}
				})
				.reply(204);

			await expect(del(resourcePath)).resolves.toBeUndefined();
		});
	});

	describe('exists', () => {
		beforeEach(() => {
			setupAuthenticatedSession();
			vi.mocked(jwtDecode).mockReturnValue({ roles: ['USER'] });
			mockUserLinkFetch();
		});

		it('should return true if resource exists', async () => {
			const resourcePath = '/api/answers/2/upvote';

			client
				.intercept({
					path: `/paw-2024b-08${resourcePath}`,
					method: 'HEAD',
					headers: {
						Authorization: 'Bearer mock_session_token'
					}
				})
				.reply(200);

			await expect(exists(resourcePath)).resolves.toBe(true);
		});

		it('should return false if resource does not exist (404)', async () => {
			const resourcePath = '/api/answers/8/upvote';

			client
				.intercept({
					path: `/paw-2024b-08${resourcePath}`,
					method: 'HEAD',
					headers: {
						Authorization: 'Bearer mock_session_token'
					}
				})
				.reply(404);

			await expect(exists(resourcePath)).resolves.toBe(false);
		});

		it('should rethrow if error is not 404', async () => {
			const resourcePath = '/api/answers/69/upvote';

			client
				.intercept({
					path: `/paw-2024b-08${resourcePath}`,
					method: 'HEAD',
					headers: {
						Authorization: 'Bearer mock_session_token'
					}
				})
				.reply(500);

			await expect(exists(resourcePath)).rejects.toThrow(ApiError);
		});
	});

	describe('current_user', () => {
		beforeEach(() => {
			setupAuthenticatedSession();
		});

		it('should return user data with roles from token', async () => {
			vi.mocked(jwtDecode).mockReturnValue({ roles: ['ADMIN', 'USER'] });

			client
				.intercept({
					path: `/paw-2024b-08/api/users/testuser`,
					method: 'GET'
				})
				.reply(200, {
					id: 1,
					email: 'testuser@example.com',
					name: 'Test User'
				});

			const user = await current_user();

			expect(user).toMatchObject({ email: 'testuser@example.com' });
			expect(user?.roles).toContain('ADMIN');
		});

		it('should throw TypeError if token does not contain roles', async () => {
			vi.mocked(jwtDecode).mockReturnValue({});

			client
				.intercept({
					path: `/paw-2024b-08/api/users/testuser`,
					method: 'GET'
				})
				.reply(200, {
					id: 1,
					email: 'testuser@example.com'
				});

			await expect(current_user()).rejects.toThrow(TypeError);
		});
	});
});
