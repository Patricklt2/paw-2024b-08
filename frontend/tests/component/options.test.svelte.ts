import './setup.mock';

import { render, screen, fireEvent } from '@testing-library/svelte';
import Options from '../../src/lib/components/Options.svelte';
import { vi, describe, test, expect } from 'vitest';
import { base } from '$app/paths';
import '@testing-library/jest-dom/vitest';
import { on } from 'svelte/events';

describe('OptionsMenu Component', () => {
	const mockClose = vi.fn();
	const mockOnDelete = vi.fn();

	test('renders menu with report option', () => {
		render(Options, {
			props: { resource: 'threads/123', onclose: mockClose }
		});

		expect(screen.getByTestId('options-menu')).toBeInTheDocument();
		expect(screen.getByTestId('options-report')).toHaveAttribute(
			'href',
			`${base}/create/report/threads/123`
		);
	});

	test('renders delete button when onclick prop provided', () => {
		render(Options, {
			props: { resource: 'threads/123', onclose: mockClose, ondelete: mockOnDelete }
		});

		expect(screen.getByTestId('options-delete'));
	});

	test('does not render delete button without onclick prop', () => {
		render(Options, {
			props: { resource: 'threads/123', onclose: mockClose }
		});

		expect(screen.queryByTestId('options-delete')).not.toBeInTheDocument();
	});

	test('clicking delete button triggers onclick', async () => {
		render(Options, {
			props: { resource: 'threads/123', onclose: mockClose, ondelete: mockOnDelete }
		});

		const deleteButton = screen.getByTestId('options-delete');
		await fireEvent.click(deleteButton);

		expect(mockOnDelete).toHaveBeenCalledTimes(1);
	});

	//TODO needs the modal to be working first
	test('clicking report triggers report', async () => {
		render(Options, {
			props: { resource: 'threads/123', onclose: mockClose }
		});

		const reportButton = screen.getByTestId('options-report');
		await fireEvent.click(reportButton);
	});
});
