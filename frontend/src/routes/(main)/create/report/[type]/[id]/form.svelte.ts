import type { Report, Resources } from '$lib/types/api';

import { ApiError, create } from '$lib/modules/api.svelte';
import { fail, redirect } from '@sveltejs/kit';
import { base } from '$app/paths';

import forms from '$lib/modules/forms.svelte';

async function handler(form: FormData) {
	const type = form.get('type');
	form.delete('type');

	let report;
	try {
		[report] = await create<Report>(`reports/${type}` as Resources, form, 'report');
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

	redirect(303, base);
}

export const { onsubmit, form, reset } = forms<typeof handler>(handler);
