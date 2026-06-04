import type { LayoutLoad } from './$types';

import { error } from '@sveltejs/kit';

export const load = (async ({ parent }) => {
	const { user } = await parent();
	if (!user?.admin) {
		error(401);
	}
}) satisfies LayoutLoad;
