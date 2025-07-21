import { render, screen, fireEvent, waitFor } from '@testing-library/svelte';
import { describe, test, expect, vi } from 'vitest';
import '@testing-library/jest-dom/vitest';
import Markdown from "$lib/components/Markdown.svelte";

describe('Markdown Component', () => {
    test('renders basic markdown content', async () => {
        const testContent = '# Hello World\n\n**This is bold text**.';

        render(Markdown, {
            props: {
                value: testContent,
                editor: false
            }
        });

        expect(screen.getByRole('heading', { level: 1 })).toHaveTextContent('Hello World');
        expect(screen.getByText('This is bold text')).toBeInTheDocument();
        expect(screen.getByText('This is bold text')).toHaveStyle('font-weight: bold');
    });

    test('renders code blocks with syntax highlighting', async () => {
        const codeContent = "```js\nconst x = 1;\n```";

        render(Markdown, {
            props: {
                value: codeContent,
                editor: false
            }
        });

        const codeBlock = screen.getByRole('code');
        expect(codeBlock).toBeInTheDocument();
        expect(codeBlock).toHaveClass('language-js');
    });

    test('handles image attachments', async () => {
        const imageMarkdown = '![alt text](image.png)';

        render(Markdown, {
            props: {
                value: imageMarkdown,
                editor: false
            }
        });

        const img = screen.getByAltText('alt text');
        expect(img).toBeInTheDocument();
        expect(img).toHaveAttribute('src', 'image.png');
    });
});