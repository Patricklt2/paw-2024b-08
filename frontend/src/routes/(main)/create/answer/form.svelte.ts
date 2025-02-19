import { ApiError, create } from '$lib/modules/api.svelte';
import { fail, redirect } from '@sveltejs/kit';
import { base } from '$app/paths';

import forms from '$lib/modules/forms.svelte';

async function handler(form: FormData) {
	console.log('Answer form', form);

	let resource;
	try {
		if (form.has('thread')) {
			resource = await create('answers', form);
		} else {
			// @ts-expect-error SUDO
			resource = await create(`answers/${form.get('answer')}`, form);
		}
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

	if (!resource) {
		return fail(500, {
			error: {
				message: 'An unexpected error occurred',
				status: 500
			}
		});
	}

	const id = resource.split('/').pop();
	redirect(303, `${base}/answer/${id}`);
}

export const { onsubmit, form } = forms<typeof handler>(handler);
