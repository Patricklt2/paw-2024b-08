import {render, fireEvent, screen } from '@testing-library/svelte';
import Toast from '../../src/lib/components/Toast.svelte';
import { describe, test, expect, vi } from 'vitest';
import '@testing-library/jest-dom/vitest';

describe('Toast Component', () => {
    const testMessage = 'Test toast message';

    test('renders with the correct message', () => {
        render(Toast, { props: { message: testMessage } });

        expect(screen.getByTestId('toast-test')).toBeInTheDocument();
        expect(screen.getByText(testMessage)).toBeInTheDocument();
    });

    test('applies correct styling classes', () => {
        const { container } = render(Toast, { props: { message: testMessage } });

        const dialog = container.querySelector('dialog');
        expect(dialog).toHaveClass('fixed');
        expect(dialog).toHaveClass('bottom-[2%]');
        expect(dialog).toHaveClass('left-[99%]');
        expect(dialog).toHaveClass('rounded-2xl');
    });

    test('has a close button', () => {
        render(Toast, { props: { message: testMessage } });

        const closeButton = screen.getByRole('button', { name: '×' });
        expect(closeButton).toBeInTheDocument();
        expect(closeButton).toHaveClass('cursor-pointer');
        expect(closeButton).toHaveClass('opacity-100');
    });

    test('closes when clicking the close button', async () => {
        console.error = vi.fn();

        HTMLDialogElement.prototype.close = vi.fn();
        HTMLDialogElement.prototype.show = vi.fn();
        HTMLFormElement.prototype.requestSubmit = vi.fn();

        window.Element.prototype.animate = vi.fn().mockImplementation(() => ({
            finished: Promise.resolve(),
            cancel: vi.fn()
        }));

        render(Toast, { props: { message: testMessage } });

        const closeButton = screen.getByRole('button', { name: '×' });
        await fireEvent.click(closeButton);

        expect(HTMLDialogElement.prototype.close).toHaveBeenCalled();
        vi.restoreAllMocks();
    });
});