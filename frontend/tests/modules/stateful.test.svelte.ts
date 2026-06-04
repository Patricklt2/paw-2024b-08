import { describe, it, expect } from 'vitest';
import type { NavigationTarget } from '@sveltejs/kit';
import { preserve, restore } from '../../src/lib/modules/statefull.svelte'; 

function createTarget(routeId: string | null, href: string): NavigationTarget {
	return {
		route: { id: routeId },
		url: new URL(href, 'http://localhost'),
		params: {}
	} as NavigationTarget;
}

describe('History State Manager', () => {
	it('should return undefined and do nothing if either target is null', () => {
		const target = createTarget('/home', '/');
		const data = { scroll: 0 };

		expect(preserve(null, target, data)).toBeUndefined();
		expect(preserve(target, null, data)).toBeUndefined();

		expect(restore(null, target)).toBeUndefined();
		expect(restore(target, null)).toBeUndefined();
	});

	it('should preserve and restore state between DIFFERENT routes using route.id', () => {
		const fromTarget = createTarget('/home', '/');
		const toTarget = createTarget('/about', '/about');
		const savedData = { scrollY: 500, expanded: true };

		preserve(fromTarget, toTarget, savedData);

		const restoredData = restore(toTarget, fromTarget);

		expect(restoredData).toEqual(savedData);
	});

	it('should preserve and restore state within the SAME route using url.href', () => {
		const fromTarget = createTarget('/search', '/search?q=svelte');
		const toTarget = createTarget('/search', '/search?q=kit');
		const savedData = { inputFocus: true };

		preserve(fromTarget, toTarget, savedData);

		const restoredData = restore(toTarget, fromTarget);

		expect(restoredData).toEqual(savedData);
	});

	it('should return undefined if attempting to restore unpreserved state', () => {
		const fromTarget = createTarget('/a', '/a');
		const toTarget = createTarget('/b', '/b');

		const restoredData = restore(toTarget, fromTarget);

		expect(restoredData).toBeUndefined();
	});

	it('should not cross-contaminate state between unrelated navigations', () => {
		const targetA = createTarget('/a', '/a');
		const targetB = createTarget('/b', '/b');
		const targetC = createTarget('/c', '/c');

		preserve(targetA, targetB, { id: 'A to B' });
		preserve(targetA, targetC, { id: 'A to C' });

		expect(restore(targetB, targetA)).toEqual({ id: 'A to B' });
		
		expect(restore(targetC, targetA)).toEqual({ id: 'A to C' });
	});
});