import type { Report } from '$lib/types/api';

import { ApiError, create } from '$lib/modules/api.svelte';
import { fail, redirect } from '@sveltejs/kit';
import { resolve } from '$app/paths';

import forms from '$lib/modules/forms.svelte';

async function handler(form: FormData) {
	const params = { type: form.get('type') as string };
	form.delete('type');

	let report;
	try {
		[report] = await create<Report>({ type: 'report', params }, form);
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

	if (!report) {
		return fail(500, {
			error: {
				message: 'An unexpected error occurred',
				status: 500
			}
		});
	}

	redirect(303, resolve('/'));
}

export const { onsubmit, form, reset } = forms<typeof handler>(handler);
