<script lang="ts">
	import type { LayoutProps } from './$types';

	import * as m from '$lib/paraglide/messages.js';
	import { base } from '$app/paths';
	import { page } from '$app/state';
	import { version } from '$app/environment';
	// @ts-expect-error - SvelteKit fails to find the module, but it exists
	import SearchIcon from '~icons/mdi/search';

	let { children, data }: LayoutProps = $props();

	type CurrentPage = 'home' | 'community' | 'admin' | undefined;
	let current: CurrentPage = $derived.by(() => {
		if (page.url.pathname === `${base}/`) {
			return 'home';
		} else if (page.url.pathname.startsWith(`${base}/community`)) {
			return 'community';
		} else if (page.url.pathname.startsWith(`${base}/admin`)) {
			return 'admin';
		}
	});
</script>

<div class="web grid min-h-screen w-full">
	<nav class="h-full w-full bg-sky-800 dark:bg-sky-950">
		{@render navbar(current)}
	</nav>
	<main class="w-full bg-neutral-100 dark:bg-slate-900 dark:text-gray-200">
		{@render children()}
	</main>
	<footer
		class="w-full border-t border-neutral-300 bg-neutral-100 py-6 text-center
	dark:border-slate-800 dark:bg-slate-900 dark:text-gray-400"
	>
		{@render footer()}
	</footer>
</div>

{#snippet navbar(current: CurrentPage)}
	<div class="flex h-full flex-col">
		<div class="h-3/5">
			<a href={base}>
				<img src="{base}/cached/logos/white.png?v={version}" alt="ITBA Exchange" class="h-full" />
			</a>
		</div>
		<div class="navbar-bottom mx-16 grid h-2/5 grid-flow-col">
			<div class="flex h-full flex-col justify-end">
				<div class="grid h-2/3 grid-flow-row grid-cols-3">
					{#snippet button(
						text: string,
						href: `${string}/${typeof current}` | typeof base,
						selected: boolean
					)}
						{@const classes = selected
							? 'bg-neutral-100 text-sky-800 dark:bg-slate-900 dark:text-sky-300'
							: 'bg-sky-800 text-neutral-100 hover:bg-sky-950 dark:bg-sky-950 dark:hover:bg-sky-900'}
						<a
							{href}
							class="{classes} flex items-center justify-center rounded-t-3xl px-3 text-lg font-bold transition-colors"
						>
							{text}
						</a>
					{/snippet}

					{@render button(m.navbar_home(), base, current === 'home')}
					{@render button(m.navbar_community(), `${base}/community`, current === 'community')}

					{#if data.user?.roles.includes('ADMIN')}
						{@render button(m.navbar_admin(), `${base}/admin`, current === 'admin')}
					{/if}
				</div>
			</div>
			<form
				action="{base}/search"
				onsubmit={data.searchbar.onsubmit}
				class="relative m-auto h-3/5 w-1/2"
			>
				<input
					type="text"
					name="search"
					id="search"
					class="size-full rounded-full bg-white px-3 dark:bg-slate-800 dark:text-gray-200 dark:placeholder-gray-400"
					placeholder={m.navbar_search()}
					value={page.url.searchParams.get('search') ?? data.searchbar.form()?.search ?? ''}
				/>
				<button
					type="submit"
					aria-label="Search"
					class="absolute top-0 right-0 flex h-full w-12 cursor-pointer items-center justify-center rounded-full
					bg-neutral-100 transition-colors hover:bg-neutral-300 dark:bg-slate-700 dark:text-gray-200 dark:hover:bg-slate-600"
				>
					<SearchIcon />
				</button>
			</form>
			<div class="flex h-full items-start justify-end">
				<a
					href="{base}/{data.user ? `user/${data.user.username}` : 'login'}"
					class="flex items-center justify-center rounded-full bg-neutral-100
					px-5 py-1.5 text-lg font-bold text-sky-800
					transition-colors duration-300 hover:bg-sky-950 hover:text-neutral-100
					dark:bg-slate-800 dark:text-sky-300 dark:hover:bg-slate-700 dark:hover:text-white"
				>
					{data.user ? m.navbar_profile() : m.navbar_login()}
				</a>
			</div>
		</div>
	</div>
{/snippet}

{#snippet footer()}
	<p>&copy; 2025 ITBA Exchange. {m.copyright()}.</p>
{/snippet}

<style>
	.web {
		grid-template-columns: 1fr;
		grid-template-rows: 8.5rem 1fr 5rem;
	}

	.navbar-bottom {
		grid-template-columns: 1fr 50% 1fr;
	}
</style>
