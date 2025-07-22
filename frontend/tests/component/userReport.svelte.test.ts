import { render, fireEvent, screen, waitFor } from '@testing-library/svelte';
import UserReports from '../../src/lib/components/UserReports.svelte';
import { describe, test, expect, vi } from 'vitest';
import '@testing-library/jest-dom/vitest';
import * as PREEXISTING from "./utils";
import * as api from "$lib/modules/api.svelte";

describe('Report Interface Component', () => {

    test('shows loading state when report is null', async () => {
        render(UserReports, { props: { report: null } });

        expect(screen.getByTestId("loading-test")).toBeInTheDocument();
    });

    test('displays report details when loaded', async () => {
        render(UserReports, { props: { report: PREEXISTING.mockReport } });
        
        await waitFor(() => {
            expect(screen.getByText(PREEXISTING.mockThread.title)).toBeInTheDocument();
            expect(screen.getByText(PREEXISTING.mockUser.email.split('@')[0])).toBeInTheDocument();
            expect(screen.getByText(PREEXISTING.mockReport.body)).toBeInTheDocument();
        });
    });

    test('handles accept action successfully', async () => {
        
        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        vi.mocked(api.patch).mockResolvedValue({});
        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        vi.mocked(api.del).mockResolvedValue({});

        render(UserReports, { props: { report: PREEXISTING.mockReport } });

        await waitFor(() => {
            const acceptButton = screen.getByTestId("test-accept");
            fireEvent.click(acceptButton);
        });

        await waitFor(() => {
            expect(api.patch).toHaveBeenCalledWith(
                `/api/reports/${PREEXISTING.mockReport.type}/${PREEXISTING.mockReport.id}`,
                expect.any(FormData)
            );
            expect(api.del).toHaveBeenCalledWith(
                `/api/${PREEXISTING.mockReport.type}/${PREEXISTING.mockThread.id}`
            );
        });
    });

    test('handles accept and block action successfully', async () => {
        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        vi.mocked(api.patch).mockResolvedValue({});
        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        vi.mocked(api.del).mockResolvedValue({});

        render(UserReports, { props: { report: PREEXISTING.mockReport } });

        await waitFor(() => {
            const acceptAndBlockButton = screen.getByTestId("test-block&accept");
            fireEvent.click(acceptAndBlockButton);
        });

        await waitFor(() => {
            expect(api.patch).toHaveBeenCalledWith(
                `/api/reports/${PREEXISTING.mockReport.type}/${PREEXISTING.mockReport.id}`,
                expect.any(FormData)
            );
            expect(api.del).toHaveBeenCalledWith(
                `/api/${PREEXISTING.mockReport.type}/${PREEXISTING.mockThread.id}`
            );
            expect(api.patch).toHaveBeenCalledWith(
                `${PREEXISTING.mockReport.user}`,
                expect.any(FormData)
            );
        });
    });

    test('handles reject action successfully', async () => {
        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        vi.mocked(api.patch).mockResolvedValue({});

        render(UserReports, { props: { report: PREEXISTING.mockReport } });

        await waitFor(() => {
            const rejectButton = screen.getByTestId("reject-test");
            fireEvent.click(rejectButton);
        });

        await waitFor(() => {
            expect(api.patch).toHaveBeenCalledWith(
                `/api/reports/${PREEXISTING.mockReport.type}/${PREEXISTING.mockReport.id}`,
                expect.any(FormData)
            );
            expect(api.del).not.toHaveBeenCalled();
        });
    });
    
    test('displays correct resource type content', async () => {
        const articleReport = {
            ...PREEXISTING.mockReport,
            type: 'articles',
            resource: '/api/articles/1'
        };

        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        render(UserReports, { props: { report: articleReport } });

        await waitFor(() => {
            expect(screen.getByText(PREEXISTING.mockArticle.title)).toBeInTheDocument();
        });
    });

    test('handles answer type reports correctly', async () => {
        const answerReport = {
            ...PREEXISTING.mockReport,
            type: 'answers',
            resource: '/api/answers/1'
        };

        // eslint-disable-next-line @typescript-eslint/ban-ts-comment
        // @ts-expect-error
        render(UserReports, { props: { report: answerReport } });

        await waitFor(() => {
            expect(screen.getByText(PREEXISTING.mockAnswer.body)).toBeInTheDocument();
        });
    });
});