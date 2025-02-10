import { paraglideVitePlugin } from '@inlang/paraglide-js';
import { visualizer } from 'rollup-plugin-visualizer';
import { defineConfig } from 'vitest/config';
import { sveltekit } from '@sveltejs/kit/vite';
import tailwindcss from '@tailwindcss/vite';

export default defineConfig({
	plugins: [
		sveltekit(),
		tailwindcss(),
		paraglideVitePlugin({
			project: './project.inlang',
			outdir: './src/lib/paraglide'
		}),
		...(['treemap', 'sunburst', 'network', 'flamegraph'] as const).map((template) =>
			visualizer({
				emitFile: true,
				filename: `${template}.html`,
				template
			})
		)
	],

	test: {
		include: ['src/**/*.{test,spec}.{js,ts}']
	}
});
