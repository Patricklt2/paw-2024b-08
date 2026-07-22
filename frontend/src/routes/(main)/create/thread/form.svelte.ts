import type { Thread } from '$lib/types/api';

import { ApiError, create } from '$lib/modules/api.svelte';
import { fail, redirect } from '@sveltejs/kit';
import { resolve } from '$app/paths';

import forms from '$lib/modules/forms.svelte';

async function handler(form: FormData) {
	console.log('Thread form');
	form.entries().forEach(console.log);

	let thread;
	try {
		[thread] = await create<Thread>('thread', form);
	} catch (error) {
		if (error instanceof ApiError) {
			return fail(error.status, {
				status: error.status,
				error
			});
		}

		console.error(error);
		return fail(500, {
			error: {
				message: 'An unexpected error occurred',
				status: 500
			}
		});
	}

	if (!thread) {
		return fail(500, {
			error: {
				message: 'An unexpected error occurred',
				status: 500
			}
		});
	}

	redirect(303, resolve('/(main)/thread/[id]', { id: thread.id.toString() }));
}

export const { onsubmit, form } = forms<typeof handler>(handler);
