import * as runtime from '$lib/paraglide/runtime';

let renderKey: string | null = $state(null);

/**
 * This method must only be used to trigger a rerender when the locale changes.
 */
export function renderKeyOnLanguage() {
	return renderKey;
}

export async function changeLanguage(language: runtime.Locale) {
	await runtime.setLocale(language, { reload: false });
	return (renderKey = language);
}

export const currentLanguage = runtime.getLocale;
