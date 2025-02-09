import type { Actions, PageServerLoad } from './$types';

import { fail } from '@sveltejs/kit';

export const load: PageServerLoad = async () => {
	return { user: 'svelte' };
};

export const actions = {
	default: async ({ request }) => {
		const data = await request.formData();
		const name = data.get('name');

		if (name !== 'svelte') {
			return fail(400, {
				name
			});
		}

		return {
			success: true
		};
	}
} satisfies Actions;
