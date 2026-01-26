import { paraglideVitePlugin } from '@inlang/paraglide-js';
import { visualizer } from 'rollup-plugin-visualizer';
import { defineConfig, coverageConfigDefaults, defaultExclude } from 'vitest/config';
import { sveltekit } from '@sveltejs/kit/vite';
import tailwindcss from '@tailwindcss/vite';
import icons from 'unplugin-icons/vite';

export default defineConfig(({ mode }) => ({
	esbuild: { drop: mode === 'production' ? ['console', 'debugger'] : [] },

	plugins: [
		sveltekit(),
		tailwindcss(),
		paraglideVitePlugin({
			project: './project.inlang',
			outdir: './src/lib/paraglide',
			strategy: ['localStorage', 'preferredLanguage', 'baseLocale']
		}),
		...(['treemap', 'sunburst', 'network', 'flamegraph'] as const).map((template) =>
			visualizer({ emitFile: true, filename: `${template}.html`, template })
		),
		icons({ compiler: 'svelte' })
	],

	test: {
		environment: 'jsdom',
		globals: true,
		include: [
			'src/**/*.{test,spec}.{js,ts}',
			'tests/**/*.{test,spec}.{js,ts}',
			'tests/**/*.{test,spec}.svelte.{js,ts}'
		],
		coverage: {
			exclude: [
				...coverageConfigDefaults.exclude,
				...defaultExclude,
				'src/lib/paraglide/**',
				'e2e/**',
				'build/**',
				'.svelte-kit/**'
			]
		}
	},

	resolve: process.env.VITEST ? { conditions: ['browser'] } : undefined
}));
