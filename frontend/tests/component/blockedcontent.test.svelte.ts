import './setup.mock';

import { describe, expect, test, vi } from 'vitest';
import { render, screen, waitFor } from '@testing-library/svelte';
import BlockedContent from '$lib/components/BlockedContent.svelte';
import * as PREEXISTING from './utils';
import '@testing-library/jest-dom/vitest';
import * as api from '$lib/modules/api.svelte';

describe('BlockedContent Component', () => {
	test('shows loading state when report is null', async () => {
		render(BlockedContent, { props: { report: null } });
		expect(screen.getByTestId('loading')).toBeInTheDocument();
	});

	test('displays report details when loaded', async () => {
		render(BlockedContent, { props: { report: PREEXISTING.mockReport } });

		// Wait for content to load
		await waitFor(() => {
			expect(screen.getByText(PREEXISTING.mockReport.body)).toBeInTheDocument();
			expect(screen.getByText(PREEXISTING.mockUser.email.split('@')[0])).toBeInTheDocument();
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
