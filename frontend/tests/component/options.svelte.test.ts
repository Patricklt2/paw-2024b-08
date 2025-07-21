import { render, screen, fireEvent } from '@testing-library/svelte';
import Options from '../../src/lib/components/Options.svelte';
import { vi, describe, test, expect } from 'vitest';
import { base } from '$app/paths';
import '@testing-library/jest-dom/vitest';

describe('OptionsMenu Component', () => {
    const mockOnClick = vi.fn();

    test('renders menu with report option', () => {
        render(Options, {
            props: { resource: 'threads/123' }
        });

        expect(screen.getByTestId('options-menu')).toBeInTheDocument();
        expect(screen.getByTestId('options-report')).toHaveAttribute(
            'href',
            `${base}/create/report/threads/123`
        );
    });

    test('renders delete button when onclick prop provided', () => {
        render(Options, {
            props: { resource: 'threads/123', onclick: mockOnClick }
        });

        expect(screen.getByTestId('options-delete')).toHaveTextContent('Borrar');
    });

    test('does not render delete button without onclick prop', () => {
        render(Options, {
            props: { resource: 'threads/123' }
        });

        expect(screen.queryByTestId('options-delete')).not.toBeInTheDocument();
    });

    test('clicking delete button triggers onclick', async () => {
        render(Options, {
            props: { resource: 'threads/123', onclick: mockOnClick }
        });

        const deleteButton = screen.getByTestId('options-delete');
        await fireEvent.click(deleteButton);

        expect(mockOnClick).toHaveBeenCalledTimes(1);
    });

    //TODO needs the modal to be working first
    test('clicking report triggers report', async () => {
        render(Options, {
            props: { resource: 'threads/123', onclick: mockOnClick }
        });

        const reportButton = screen.getByTestId('options-report');
        await fireEvent.click(reportButton);

    });
});