import type { NavigationTarget } from '@sveltejs/kit';

const history = $state({}) as Record<string, Record<string, unknown>>;

function key(
	from: NavigationTarget | null,
	to: NavigationTarget | null
): [string | null, string | null] {
	if (!from || !to) return [null, null];
	if (from.route.id !== to.route.id) return [from.route.id, to.route.id];
	return [from.url.href, to.url.href];
}

export function preserve(
	from: NavigationTarget | null,
	to: NavigationTarget | null,
	data: unknown
) {
	const [kf, kt] = key(from, to);

	if (!kf || !kt) {
		return undefined;
	}

	history[kt] ??= {};
	history[kt][kf] = data;
}

export function restore<T>(from: NavigationTarget | null, to: NavigationTarget | null) {
	const [kf, kt] = key(from, to);

	if (!kf || !kt) {
		return undefined;
	}

	return history[kf]?.[kt] as T | undefined;
}
