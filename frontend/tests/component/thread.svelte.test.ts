import { render, screen, waitFor, fireEvent } from '@testing-library/svelte';
import Thread from '../../src/lib/components/Thread.svelte';
import '@testing-library/jest-dom/vitest';
import { describe, test, expect, vi } from 'vitest';
import * as PREEXISTING from './utils';
import {base} from "$app/paths";
import * as api from '../../src/lib/modules/api.svelte';
import {goto} from "$app/navigation";

describe('Thread Component', () => {
    test('shows loading skeleton when thread is null', async () => {
        render(Thread, { props: { thread: null } });

        expect(screen.getAllByTestId("loading-thread-test").length).toBeGreaterThan(0);
    });

    test('shows loading for userBox', async () => {
        render(Thread, { props: { thread: PREEXISTING.mockThread } });

        expect(screen.getByTestId('user-skeleton')).toBeInTheDocument();
    });

    test('renders as link when preview=true', async () => {
        render(Thread, {
            props: {
                thread: PREEXISTING.mockThread,
                preview: true
            }
        });

        expect(screen.getAllByRole('link')[0]).toHaveAttribute(
            'href',
            `${base}/thread/${PREEXISTING.mockThread.id}`
        );
    });

    test('truncates content in preview mode', async () => {
        const longThread = {
            ...PREEXISTING.mockThread,
            body: 'This is a long text.\n' +
                'This is a very long thread body that should be truncated in preview mode.\n' +
                'This is a very long thread body that should be truncated in preview mode.\n' +
                'This is a very long thread body that should be truncated in preview mode.\n' +
                'This is a very long thread body that should be truncated in preview mode.\n' +
                'This is a very long thread body that should be truncated in preview mode.\n' +
                'This is a very long thread body that should be truncated in preview mode.\n' +
                'This is a very long thread body that should be truncated in preview mode.\n' +
                'This is a very long thread body that should be truncated in preview mode.\nSecond line.\nThird line.'
        };

        render(Thread, {
            props: {
                thread: longThread,
                preview: true
            }
        });

        expect(screen.getByTestId("preview-test")).toBeInTheDocument();
        expect(screen.queryByText('Third line.')).not.toBeInTheDocument();
    });

    test('renders full content when preview=false', async () => {
        render(Thread, {
            props: {
                thread: PREEXISTING.mockThread,
                preview: false
            }
        });

        await waitFor(() => {
            expect(screen.getByText(PREEXISTING.mockThread.body)).toBeInTheDocument();
        });
    });

    test('shows solved icon for correct threads', async () => {
        render(Thread, {
            props: {
                thread: { ...PREEXISTING.mockThread, correct: '/api/answers/1' }
            }
        });

        expect(screen.getByAltText('Solved')).toBeInTheDocument();
    });

    test('shows closed icon when thread is closed', async () => {

        render(Thread, { props: { thread: PREEXISTING.mockThread } });

        await waitFor(() => {
            expect(screen.getByTestId('closed-test')).toBeInTheDocument();
        });
    });

    test('should call delete API and navigate when successful', async () => {
        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        vi.mocked(api.del).mockResolvedValue({});
        render(Thread, { props: { thread: PREEXISTING.mockThread } });

        // Open options menu
        const optionsButton = screen.getByTestId("test-options");
        await fireEvent.click(optionsButton);

        // Click delete option
        const deleteButton = screen.getByTestId('options-delete');
        await fireEvent.click(deleteButton);

        await waitFor(() => {
            expect(api.del).toHaveBeenCalledWith(`/api/threads/${PREEXISTING.mockThread.id}`);
            expect(goto).toHaveBeenCalledWith(`${base}?deleted`);
        });
    });

    test('should open options menu when options button clicked', async () => {
        render(Thread, { props: { thread: PREEXISTING.mockThread } });

        const optionsButton = screen.getByTestId("test-options");
        await fireEvent.click(optionsButton);

        expect(screen.getByTestId('options-menu')).toBeInTheDocument();
    });
});