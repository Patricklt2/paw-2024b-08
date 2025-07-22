import { render, screen, fireEvent, waitFor } from '@testing-library/svelte';
import Community from '../../src/lib/components/Community.svelte';
import { describe, test, expect, vi } from 'vitest';
import '@testing-library/jest-dom/vitest';
import * as api from '$lib/modules/api.svelte';
import * as PREEXISTING from './utils';
import {base} from "$app/paths";
import {tick} from "svelte";

describe('Community Component', () => {
    test('shows loading state when community is null', () => {
        render(Community, { props: { community: null } });

        expect(screen.getAllByTestId("skeleton-loading").length).toBeGreaterThan(0);
    });

    test('displays community information when loaded', async () => {
        render(Community, { props: { community: PREEXISTING.mockCommunity } });

        await waitFor(() => {
            expect(screen.getByText(PREEXISTING.mockCommunity.name)).toBeInTheDocument();
            expect(screen.getByText(PREEXISTING.mockCommunity.description)).toBeInTheDocument();
            expect(screen.getByAltText(PREEXISTING.mockCommunity.name)).toBeInTheDocument();
        });
    });

    test('renders linked version when linked=true', async () => {
        render(Community, {
            props: {
                community: PREEXISTING.mockCommunity,
                linked: true
            }
        });

        const link = screen.getByRole('link');
        expect(link).toHaveAttribute(
            'href',
            `${base}/community/${PREEXISTING.mockCommunity.name}`
        );
    });

    test('displays community stats when meta loads', async () => {
        render(Community, { props: { community: PREEXISTING.mockCommunity } });

        await waitFor(() => {
            expect(screen.getAllByTestId("test-meta").length).toBeGreaterThanOrEqual(3);
        });
    });

    describe('Follow Button', () => {
        test('shows follow button when onfollow prop is provided', async () => {
            const mockFollow = vi.fn();

            render(Community, {
                props: {
                    community: PREEXISTING.mockCommunity,
                    onfollow: mockFollow
                }
            });

            await waitFor(() => {
                expect(screen.getByTestId("test-button")).toBeInTheDocument();
            });
        });

        test('calls unfollow when clicked', async () => {
            const mockFollow = vi.fn();
            render(Community, {
                props: {
                    community: PREEXISTING.mockCommunity,
                    onfollow: mockFollow
                }
            });

            await tick();

            const followButton = screen.getByTestId("test-button");
            await fireEvent.click(followButton);

            expect(mockFollow).toHaveBeenCalledWith(false);
        });

        test('loading state while following is still loading', async () => {
            const mockFollow = vi.fn(() => new Promise(() => {}));
            render(Community, {
                props: {
                    community: PREEXISTING.mockCommunity,
                    onfollow: mockFollow
                }
            });

            const button = screen.queryByTestId("test-button");

            expect(button).not.toBeInTheDocument();
        });
    });

    test('shows error when meta loading fails', async () => {
        vi.mocked(api.request).mockRejectedValueOnce(new Error('Failed to load'));

        render(Community, { props: { community: PREEXISTING.mockCommunity } });

        await waitFor(() => {
            expect(screen.getAllByText(/error/i).length).toBeGreaterThanOrEqual(1);
        });
    });
});