import * as runtime from '$lib/paraglide/runtime';

let renderKey: string | null = $state(null);

runtime.defineSetLocale(function (newLocale) {
	localStorage.setItem('locale', newLocale);
	return (renderKey = newLocale);
});

runtime.defineGetLocale(function () {
	const lang = localStorage.getItem('locale') || navigator.language;
	return runtime.isAvailableLocale(lang)
		? (lang as runtime.AvailableLanguageTag)
		: runtime.baseLocale;
});

/**
 * This method must only be used to trigger a rerender when the locale changes.
 */
export function renderKeyOnLanguage() {
	return renderKey;
}

export const changeLanguage = runtime.setLocale;
export const currentLanguage = runtime.getLocale;
