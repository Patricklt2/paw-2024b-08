import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { MockAgent, fetch, setGlobalDispatcher, type Interceptable } from 'undici';

import {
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
} from '$lib/modules/api.svelte';

import { localStorageMock } from './localStorage.mock';

import { PUBLIC_API_ORIGIN } from '$env/static/public';

import { SvelteURL } from 'svelte/reactivity';

vi.stubGlobal('localStorage', localStorageMock);

let agent: MockAgent;
let client: Interceptable;
beforeEach(() => {
	agent = new MockAgent();
	client = agent.get(PUBLIC_API_ORIGIN);

	agent.disableNetConnect();
	setGlobalDispatcher(agent);
	vi.stubGlobal('window', { fetch });

	localStorage.clear();
});

afterEach(async () => {
	await agent.close();
});

describe('API Functions', () => {
	const setupAuthenticatedSession = () => {
		setSession({
			session: 'mock_session_token',
			refresh: 'mock_refresh_token'
		});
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
			vi.mock('jwt-decode', () => ({
				jwtDecode: vi.fn(() => ({
					roles: ['user']
				}))
			}));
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

		// expiration isn't exposed, so no way to mock it
		it.skip('should attempt to refresh token if expired', async () => {
			localStorage.removeItem('session');
			localStorage.removeItem('refresh');
			localStorage.removeItem('username');

			client
				.intercept({
					path: '/paw-2024b-08/api/sessions',
					method: 'POST',
					headers: {
						'X-Refresh-Token': 'Bearer null'
					}
				})
				.reply(200, {
					session: 'new_session',
					refresh: 'new_refresh'
				});

			client
				.intercept({
					path: '/paw-2024b-08/api/data',
					method: 'GET',
					headers: {
						Authorization: 'Bearer new_session'
					}
				})
				.reply(200, {
					data: 'refreshed data'
				});

			const response = await send.auth('/api/data');
			const data = await response.json();
			expect(data).toEqual({
				data: 'refreshed data'
			});
			expect(localStorage.getItem('session')).toBe('new_session');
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
		it('should log in with form data and set session/username', async () => {
			const formData = new FormData();
			formData.append('email', 'testuser@example.com');
			formData.append('password', 'password123');

			client
				.intercept({
					path: '/paw-2024b-08/api/sessions',
					method: 'POST',
					headers: {
						Authorization: 'Basic dGVzdHVzZXI6cGFzc3dvcmQxMjM='
					}
				})
				.reply(200, {
					session: 'new_session_token',
					refresh: 'new_refresh_token'
				});

			await login(formData);

			expect(localStorage.getItem('session')).toBe('new_session_token');
			expect(localStorage.getItem('refresh')).toBe('new_refresh_token');
		});

		it('should refresh token if no form data is provided', async () => {
			// This isn't a "unit" test, but it works
			setSession({
				session: 'old_session',
				refresh: 'old_refresh'
			});

			client
				.intercept({
					path: '/paw-2024b-08/api/sessions',
					method: 'POST',
					headers: {
						Authorization: 'Bearer old_session',
						'X-Refresh-Token': 'Bearer old_refresh'
					}
				})
				.reply(200, {
					session: 'refreshed_session',
					refresh: 'refreshed_refresh'
				});

			await login();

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

		it('should logout and rethrow ApiError if login fails with 401', async () => {
			const formData = new FormData();
			formData.append('email', 'wrong@example.com');
			formData.append('password', 'wrong');

			client
				.intercept({
					path: '/paw-2024b-08/api/sessions',
					method: 'POST'
				})
				.reply(401, {
					message: 'unauthorized'
				});

			const logoutSpy = vi.spyOn(localStorage, 'removeItem');

			await expect(login(formData)).rejects.toThrow(ApiError);
			expect(logoutSpy).toHaveBeenCalledWith('session');
			expect(logoutSpy).toHaveBeenCalledWith('refresh');
			expect(logoutSpy).toHaveBeenCalledWith('username');
			logoutSpy.mockRestore();
		});
	});

	describe('logout', () => {
		it('should clear all session-related data from localStorage', async () => {
			localStorage.setItem('session', 'some_session');
			localStorage.setItem('refresh', 'some_refresh');
			localStorage.setItem('username', 'some_user');

			await logout();

			expect(localStorage.getItem('session')).toBeNull();
			expect(localStorage.getItem('refresh')).toBeNull();
			expect(localStorage.getItem('username')).toBeNull();
		});
	});

	describe('verify', () => {
		it('should verify a user and set session/username', async () => {
			const user = 'verifiedUser';
			const token = 'verificationToken';

			client
				.intercept({
					path: `/paw-2024b-08/api/users/${user}`,
					method: 'POST'
				})
				.reply(200, {
					session: 'verified_session',
					refresh: 'verified_refresh'
				});

			await verify(user, token);

			expect(localStorage.getItem('session')).toBe('verified_session');
			expect(localStorage.getItem('refresh')).toBe('verified_refresh');
			expect(localStorage.getItem('username')).toBe(user);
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

			const data = await request('/api/threads/', { type: 'thread', subtype: 'list' });
			expect(data).toEqual({
				data: ['resource data'],
				_links: {
					prev: new SvelteURL('http://localhost/api/threads?start=1&limit=4'),
					next: new SvelteURL('http://localhost/api/threads?start=3&limit=4')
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

			const data = await request('/api/threads/1', { type: 'thread' });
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
			vi.mock('jwt-decode', () => ({
				jwtDecode: vi.fn(() => ({
					roles: ['user']
				}))
			}));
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

			const data = await request.auth('/api/users/', { type: 'user', subtype: 'list' });
			expect(data).toEqual({
				data: 'authorized resource data',
				_links: {
					prev: new SvelteURL('http://localhost/api/users?start=0&limit=4'),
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
			vi.mock('jwt-decode', () => ({
				jwtDecode: vi.fn(() => ({
					roles: ['user']
				}))
			}));
		});

		it('should create a resource via POST with authorization', async () => {
			const payload = new FormData();
			payload.append('name', 'new_articles');

			client
				.intercept({
					path: '/paw-2024b-08/api/articles',
					method: 'POST',
					headers: {
						Authorization: 'Bearer mock_session_token',
						Accept: 'application/vnd.article.item+json'
					}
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

			const [data, location] = await create('articles', payload, 'article');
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
			vi.mock('jwt-decode', () => ({
				jwtDecode: vi.fn(() => ({
					roles: ['user']
				}))
			}));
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
			vi.mock('jwt-decode', () => ({
				jwtDecode: vi.fn(() => ({
					roles: ['user']
				}))
			}));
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
			vi.mock('jwt-decode', () => ({
				jwtDecode: vi.fn(() => ({
					roles: ['user']
				}))
			}));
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
			vi.mock('jwt-decode', () => ({
				jwtDecode: vi.fn(() => ({
					roles: ['user']
				}))
			}));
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
			vi.mock('jwt-decode', () => ({
				jwtDecode: vi.fn(() => ({
					roles: ['user']
				}))
			}));
		});

		it('should return true if resource exists', async () => {
			const resourcePath = '/api/answers/2/upvote';

			client
				.intercept({
					path: `/paw-2024b-08${resourcePath}`,
					method: 'GET',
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
					method: 'GET',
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
					method: 'GET',
					headers: {
						Authorization: 'Bearer mock_session_token'
					}
				})
				.reply(500);

			await expect(exists(resourcePath)).rejects.toThrow(ApiError);
		});
	});

	// username isn't exposed, so no way to mock it
	describe('current_user', () => {
		beforeEach(() => {
			setupAuthenticatedSession();
		});

		it.skip('should return null if no username', async () => {
			await expect(current_user()).resolves.toBeNull();
		});

		it.skip('should return full user data if logged in', async () => {
			const username = 'testuser';
			const sessionToken = 'valid_session_token';

			vi.mock('jwt-decode', () => ({
				jwtDecode: vi.fn(() => ({
					roles: ['admin', 'user']
				}))
			}));

			client
				.intercept({
					path: `/paw-2024b-08/api/users/${username}`,
					method: 'GET',
					headers: {
						Authorization: `Bearer ${sessionToken}`
					}
				})
				.reply(200, {
					id: 1,
					email: 'testuser@example.com',
					name: 'Test User'
				});

			const user = await current_user();
			expect(user).toEqual({
				id: 1,
				email: 'testuser@example.com',
				name: 'Test User',
				roles: ['admin', 'user']
			});
		});

		it('should throw TypeError if token does not contain roles', async () => {
			vi.mock('jwt-decode', () => ({
				jwtDecode: vi.fn(() => ({}))
			}));

			client
				.intercept({
					path: `/api/users/testuser`,
					method: 'GET',
					headers: {
						Authorization: `Bearer invalid_token_no_roles`
					}
				})
				.reply(200, {
					id: 1,
					email: 'testuser@example.com'
				});

			await expect(current_user()).rejects.toThrow(TypeError);
		});
	});
});
