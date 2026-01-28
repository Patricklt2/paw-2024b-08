import type { Community } from '$lib/types/api';

import { ApiError, create } from '$lib/modules/api.svelte';
import { fail, redirect } from '@sveltejs/kit';
import { base } from '$app/paths';

import forms from '$lib/modules/forms.svelte';

async function handler(form: FormData) {
	let community;
	try {
		[community] = await create<Community>('communities', form, 'community');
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

	if (!community) {
		return fail(500, {
			error: {
				message: 'An unexpected error occurred',
				status: 500
			}
		});
	}

	redirect(303, `${base}/community/${community.name}`);
}

export const { onsubmit, form, reset } = forms<typeof handler>(handler);
