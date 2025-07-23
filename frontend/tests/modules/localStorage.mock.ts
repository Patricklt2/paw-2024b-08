const storage = (function () {
	let store: Record<string, string> = {};
	return {
		getItem: (key: string) => store[key] || null,
		setItem: (key: string, value: string) => {
			store[key] = value.toString();
		},
		removeItem: (key: string) => {
			delete store[key];
		},
		clear: () => {
			store = {};
		}
	};
})();

export const localStorageMock = new Proxy(storage, {
	get(target, prop) {
		if (prop in target) {
			return target[prop as keyof typeof target];
		}

		if (typeof prop === 'string') {
			return target.getItem(prop);
		}
	},
	set(target, prop, value) {
		if (!(prop in target) && typeof prop === 'string') {
			target.setItem(prop, value);
			return true;
		}

		return false;
	}
});
