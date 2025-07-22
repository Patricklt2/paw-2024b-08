import { render, screen } from '@testing-library/svelte';
import Tag from '../../src/lib/components/Tag.svelte';
import '@testing-library/jest-dom/vitest';
import {describe, vi, test, expect} from 'vitest';
import { base } from '$app/paths';
import * as m from '$lib/paraglide/messages.js';

vi.mock('$lib/paraglide/messages.js', () => ({
    tags: vi.fn()
}));

describe('Tags Component', () => {
    test('renders tag with correct link and styling', () => {
        render(Tag, {
            props: { tag: 'svelte' }
        });

        const link = screen.getByRole('link');
        expect(link).toHaveAttribute('href', `${base}/search?filter=svelte`);
        expect(link).toHaveTextContent('#svelte');
        expect(link).toHaveClass('bg-sky-200');
        expect(link).toHaveClass('hover:bg-cyan-600');
    });

    test('renders loading state when no tag provided', () => {
        render(Tag, {
            props: {} // No tag
        });

        const link = screen.getByRole('link');
        expect(link).toHaveAttribute('href', '#');
        expect(link).toHaveTextContent('...');
    });

    test('uses message function when available', () => {
        render(Tag, {
            props: { tag: 'svelte' }
        });

        expect(m.tags).toHaveBeenCalledWith({ tag: 'svelte' });
        expect(screen.getByText('#svelte')).toBeInTheDocument();
    });

    test('falls back to raw tag if message returns undefined', () => {
        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        vi.mocked(m.tags).mockReturnValueOnce(undefined);

        render(Tag, {
            props: { tag: 'svelte' }
        });

        expect(screen.getByText('#svelte')).toBeInTheDocument();
    });
})