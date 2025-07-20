import {describe, expect, test, vi} from "vitest";
import {fireEvent, render, screen, waitFor} from "@testing-library/svelte";
import BlockedContent from "$lib/components/BlockedContent.svelte";
import * as PREEXISTING from "./utils";
import '@testing-library/jest-dom/vitest';
import * as api from "$lib/modules/api.svelte";
import Toast from "$lib/components/Toast.svelte";

describe('BlockedContent Component', () => {
    test('shows loading state when report is null', () => {
        render(BlockedContent, { props: { report: null } });
        expect(screen.getByText(/loading/i)).toBeInTheDocument();
    });

    test('displays report details when loaded', async () => {
        render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

        // Wait for content to load
        await waitFor(() => {
            expect(screen.getByText(PREEXISTING.mockReport.body)).toBeInTheDocument();
            expect(screen.getByText(PREEXISTING.mockUser.email.split('@')[0])).toBeInTheDocument();
            expect(screen.getByText(PREEXISTING.mockThread.title)).toBeInTheDocument();
        });
    });

    test('handles thread reports correctly', async () => {
        render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

        await waitFor(() => {
            const link = screen.getByRole('link', { name: /report title/i });
            expect(link).toHaveAttribute('href', `/thread/${PREEXISTING.mockThread.id}`);
        });
    });

    test('handles answer reports correctly', async () => {
        const answerReport = {
            ...PREEXISTING.mockReport,
            type: 'answers',
            resource: '/api/answers/1'
        };

        vi.mocked(api.request).mockImplementation(async (url) => {
            if (url === answerReport.user) return PREEXISTING.mockUser;
            if (url === answerReport.resource) return PREEXISTING.mockAnswer;
            throw new Error('Not found');
        });

        render(BlockedContent, { props: { report: answerReport } });

        await waitFor(() => {
            const link = screen.getByRole('link', { name: /report answer/i });
            expect(link).toHaveAttribute('href', `/answer/${PREEXISTING.mockAnswer.id}`);
            expect(screen.getByText(PREEXISTING.mockAnswer.body)).toBeInTheDocument();
        });
    });

    test('handles article reports correctly', async () => {
        const articleReport = {
            ...PREEXISTING.mockReport,
            type: 'articles',
            resource: '/api/articles/1'
        };


        vi.mocked(api.request).mockImplementation(async (url) => {
            if (url === articleReport.user) return PREEXISTING.mockUser;
            if (url === articleReport.resource) return PREEXISTING.mockArticle;
            throw new Error('Not found');
        });

        render(BlockedContent, { props: { report: articleReport } });

        await waitFor(() => {
            const link = screen.getByRole('link', { name: /report title/i });
            expect(link).toHaveAttribute('href', `/article/${PREEXISTING.mockArticle.id}`);
            expect(screen.getByText(PREEXISTING.mockArticle.title)).toBeInTheDocument();
        });
    });

    test('handles unblock action successfully', async () => {
        vi.mocked(api.patch).mockResolvedValue({});

        render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

        // Wait for content to load
        await screen.findByText(PREEXISTING.mockThread.title);

        const unblockButton = screen.getByRole('button', { name: /unblock/i });
        await fireEvent.click(unblockButton);

        await waitFor(() => {
            expect(api.patch).toHaveBeenCalledWith(
                `/api/reports/${PREEXISTING.mockReport.type}/${PREEXISTING.mockReport.id}`,
                expect.any(FormData)
            );
        });
    });

    test('shows error when unblock fails', async () => {
        vi.mocked(api.patch).mockRejectedValue(new Error('Api error'));

        render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

        await screen.findByText(PREEXISTING.mockThread.title);
        const unblockButton = screen.getByRole('button', { name: /unblock/i });
        await fireEvent.click(unblockButton);

        // Verify Toast is shown (since Toast is mocked, we can check if it was called)
        await waitFor(() => {
            expect(Toast).toHaveBeenCalled();
        });
    });

    test('shows error when data loading fails', async () => {
        vi.mocked(api.request).mockRejectedValue(new Error('Failed to load'));

        render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

        await waitFor(() => {
            expect(Toast).toHaveBeenCalled();
        });
    });
});