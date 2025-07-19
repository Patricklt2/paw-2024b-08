import { render, fireEvent, screen, waitFor } from '@testing-library/svelte';
import Answer from '../../src/lib/components/Answer.svelte';
import * as API from '../../src/lib/types/api';
import '@testing-library/jest-dom/vitest';
import { describe, test, beforeEach, expect, vi } from 'vitest';
import * as api from '../../src/lib/modules/api.svelte';
import { goto } from '$app/navigation';

// Mock the API module
vi.mock('../../src/lib/modules/api.svelte', () => ({
    del: vi.fn(),
    exists: vi.fn(),
    put: vi.fn(),
    request: vi.fn()
}));

// Mock the navigation
vi.mock('$app/navigation', () => ({
    goto: vi.fn()
}));

// Mock the toast component
vi.mock('../../src/lib/components/Toast.svelte', () => ({
    default: vi.fn()
}));

describe('Answer Component', () => {
const mockAnswer: API.Answer = {
  id: 1,
  body: 'Test answer body',
  created_at: '2023-01-01T00:00:00Z',
  meta: '/api/answers/1/metadata',
  user: '/api/users/user-123',
  parent: '/api/threads/456',
  images: [
    '/api/images/answer-1-img1',
    '/api/images/answer-1-img2'
  ]
};

const mockAnswerMetadata: API.AnswerMetadata = {
  upvotes: 42,
  answers: 3
};

const mockUser: API.User = {
  email: 'testuser@example.com',
  language: 'en',
  rank: 1,
  roles: ['USER'],
  image: '/api/images/user-avatar-123'
};


const mockResolvedAnswer = {
  ...mockAnswer,
  user: mockUser,
  meta: mockAnswerMetadata,

  resolvedImages: [
    { url: '/api/images/answer-1-img1', alt: 'Diagram 1' },
    { url: '/api/images/answer-1-img2', alt: 'Screenshot' }
  ]
};

    beforeEach(() => {
    vi.clearAllMocks();
    
    vi.mocked(api.request).mockImplementation(async (url) => {
        if (url === '/api/answers/1/metadata') {
        return mockAnswerMetadata;
        }
        if (url === '/api/users/user-123') {
        return mockUser;
        }
        throw new Error('Not found');
    });
    });

    test('shows loading state when answer is null', () => {
        render(Answer, { props: { answer: null } });

        expect(screen.getByRole('Upvote')).toBeInTheDocument();
        expect(screen.getAllByTestId('skeleton-loader')).toHaveLength(2);
    });

    test('displays answer content when loaded', async () => {
        render(Answer, { props: { answer: mockAnswer } });

        expect(await screen.findByText('Test answer body')).toBeInTheDocument();
        expect(screen.getByText('testuser')).toBeInTheDocument();
        expect(screen.getByText('42')).toBeInTheDocument();
    });

    test('handles upvote interaction', async () => {
        const { component } = render(Answer, {
            props: {
                answer: mockAnswer,
                correct: false
            }
        });

        const upvoteButton = await screen.findByLabelText('Upvote');
        await fireEvent.click(upvoteButton);

        // Verify the upvote function was triggered
        // (We can't test the internal function directly, but we can test the visual result)
        await waitFor(() => {
            expect(upvoteButton).toHaveAttribute('aria-label', 'Remove upvote');
        });
    });

    test('shows correct answer indicator when correct=true', async () => {
        render(Answer, {
            props: {
                answer: mockAnswer,
                correct: true
            }
        });

        expect(await screen.findByAltText('Solved')).toBeInTheDocument();
    });

    test('shows mark correct button when owner=true', async () => {
        const mockOnCorrect = vi.fn();
        render(Answer, {
            props: {
                answer: mockAnswer,
                owner: true,
                oncorrect: mockOnCorrect
            }
        });

        const markCorrectButton = await screen.findByTitle('Mark as correct');
        await fireEvent.click(markCorrectButton);

        expect(mockOnCorrect).toHaveBeenCalledWith(mockAnswer.id);
    });

    test('shows options menu when clicked', async () => {
        render(Answer, { props: { answer: mockAnswer } });

        const optionsButton = screen.getByLabelText('Options');
        await fireEvent.click(optionsButton);

        // Since Options is mocked, we can't test its content directly
        // But we can test that the click handler was triggered
        expect(screen.queryByTestId('options-menu')).toBeInTheDocument();
    });

    test('displays error toast when upvote fails', async () => {
        // Mock the API to reject
        vi.mocked(api.put).mockRejectedValue(new Error('API error'));

        render(Answer, { props: { answer: mockAnswer } });

        const upvoteButton = await screen.findByLabelText('Upvote');
        await fireEvent.click(upvoteButton);

        // Verify error toast is shown
        await waitFor(() => {
            expect(screen.getByText('Failed to upvote answer')).toBeInTheDocument();
        });
    });

    test('handles user loading states', async () => {
        // Mock the request to resolve after a delay
        vi.mocked(api.request).mockImplementation(() =>
            new Promise(resolve => setTimeout(() => resolve(mockAnswer.user), 100))
        );

        render(Answer, { props: { answer: mockAnswer } });

        // Initial loading state
        expect(screen.getByRole('status')).toBeInTheDocument();

        // Wait for user to load
        expect(await screen.findByText('Test User')).toBeInTheDocument();
    });

    test('shows error when user fails to load', async () => {
        vi.mocked(api.request).mockRejectedValue(new Error('User not found'));

        render(Answer, { props: { answer: mockAnswer } });

        expect(await screen.findByText(/error/i)).toBeInTheDocument();
    });

    test('handles delete action from options', async () => {

        render(Answer, { props: { answer: mockAnswer } });

        // Open options
        const optionsButton = screen.getByLabelText('Options');
        await fireEvent.click(optionsButton);

        // Click delete (since Options is mocked, we'll simulate the action)
        const deleteButton = screen.getByText('Delete'); // Assuming this is in your Options component
        await fireEvent.click(deleteButton);

        await waitFor(() => {
            expect(api.del).toHaveBeenCalledWith(`/api/answers/${mockAnswer.id}`);
            expect(goto).toHaveBeenCalled();
        });
    });

    test('renders markdown content correctly', async () => {
        const answerWithMarkdown = {
            ...mockAnswer,
            body: '**Bold text** and [link](https://example.com)',
            images: ['image1.jpg', 'image2.png']
        };

        render(Answer, { props: { answer: answerWithMarkdown } });

        // Test bold text rendering
        expect(await screen.findByText('Bold text')).toBeInTheDocument();
        expect(screen.getByText('Bold text')).toHaveStyle('font-weight: bold');

        // Test link rendering
        const link = screen.getByRole('link', { name: 'link' });
        expect(link).toHaveAttribute('href', 'https://example.com');

        // Test images (assuming Markdown component renders them as <img>)
        expect(screen.getAllByRole('img')).toHaveLength(3); // 1 for user, 2 for answer images
    });

    test('applies correct responsive classes', async () => {
        const { container } = render(Answer, { props: { answer: mockAnswer } });

        const answerDiv = container.querySelector('.answer');
        expect(answerDiv).toHaveClass('grid');
        expect(answerDiv).toHaveClass('gap-4');
        expect(answerDiv).toHaveClass('p-4');
    });
});