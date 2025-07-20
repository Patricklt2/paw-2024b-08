import {describe, expect, test, vi} from "vitest";
import {fireEvent, render, screen, waitFor} from "@testing-library/svelte";
import BlockedContent from "$lib/components/BlockedContent.svelte";
import * as PREEXISTING from "./utils";
import '@testing-library/jest-dom/vitest';
import * as api from "$lib/modules/api.svelte";
import {base} from "$app/paths";
import {tick} from "svelte";

describe('BlockedContent Component', () => {
    test('shows loading state when report is null', async () => {
        render(BlockedContent, { props: { report: null } });
        expect(screen.getByTestId("loading")).toBeInTheDocument();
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
            const link = screen.getByTestId("thread-report-test");
            expect(link).toHaveAttribute('href', `${base}/thread/${PREEXISTING.mockThread.id}`);
        });
    });

    test('handles answer reports correctly', async () => {
        const answerReport = {
            ...PREEXISTING.mockReport,
            type: 'answers',
            resource: '/api/answers/1'
        };

        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        render(BlockedContent, { props: { report: answerReport } });

        await waitFor(() => {
            const link = screen.getByTestId("answer-report-test");
            expect(link).toHaveAttribute('href', `${base}/answer/${PREEXISTING.mockAnswer.id}`);
            expect(screen.getByText(PREEXISTING.mockAnswer.body)).toBeInTheDocument();
        });
    });

    test('handles article reports correctly', async () => {
        const articleReport = {
            ...PREEXISTING.mockReport,
            type: 'articles',
            resource: '/api/articles/1'
        };

        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        render(BlockedContent, { props: { report: articleReport } });

        await waitFor(() => {
            const link = screen.getByTestId("article-report-test");
            expect(link).toHaveAttribute('href', `${base}/article/${PREEXISTING.mockArticle.id}`);
            expect(screen.getByText(PREEXISTING.mockArticle.title)).toBeInTheDocument();
        });
    });

    test('handles unblock action successfully', async () => {
        
        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        vi.mocked(api.patch).mockResolvedValue({});

        render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

        await tick();

        const unblockButton = screen.getByTestId("block-unblock-test");
        await fireEvent.click(unblockButton);

        await waitFor(() => {
            expect(api.patch).toHaveBeenCalledWith(
                `/api/reports/${PREEXISTING.mockReport.type}/${PREEXISTING.mockReport.id}`,
                expect.any(FormData)
            );
        });
    });

    test('shows error when data loading fails', async () => {
        vi.spyOn(api, 'request').mockRejectedValue(new Error('Api error'));


        render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

        await waitFor(() => {
            const toast = screen.getByTestId('toast-test');
            expect(toast).toBeInTheDocument();
        });
    });
});