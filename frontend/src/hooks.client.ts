import type { User } from '$lib/types/api';
import type { ServerInit } from '@sveltejs/kit';

import { current_user } from '$lib/modules/api.svelte';
import { changeLanguage } from '$lib/modules/i18n.svelte';

export const init: ServerInit = async () => {
	const user: User | null = await current_user(true, fetch);

	if (!user) {
		return;
	}

	changeLanguage(user.language);
};
