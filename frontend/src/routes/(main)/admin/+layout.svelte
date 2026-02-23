<script lang="ts">
	import type { LayoutProps } from './$types';

	import { page } from '$app/state';
	import { base } from '$app/paths';

	import * as m from '$lib/paraglide/messages.js';

	let { children }: LayoutProps = $props();

	let currentPath = $derived(page.url.pathname.split('/admin')[1]);
</script>

<div class="flex size-full flex-col pt-4 pr-4 pl-4 dark:text-gray-200">
	<h1 class="text-3xl font-bold dark:text-gray-100">{m.admin_title()}</h1>
	<div class="admin-panel grid size-full items-center justify-center gap-x-16">
		<div class="admin-panel grid size-full gap-x-6">
			<div
				class="flex size-full min-w-64 flex-col gap-y-2 pt-12 text-left text-lg font-bold *:h-fit *:w-full *:rounded-lg *:px-2 *:py-1.5"
			>
				<a href="{base}/admin/users" class={currentPath === '/users' ? 'selected' : 'not-selected'}>
					{m.admin_users()}
				</a>
				<a
					href="{base}/admin/blockedUsers"
					class={currentPath === '/blockedUsers' ? 'selected' : 'not-selected'}
				>
					{m.admin_blocked_U()}
				</a>
				<a
					href="{base}/admin/reports/threads"
					class={(currentPath === '/reports/threads' || currentPath === '/reports/answers' || currentPath === '/reports/articles') ? 'selected' : 'not-selected'}
				>
					{m.admin_reports()}
				</a>
				<a
					href="{base}/admin/blocked/threads"
					class={(currentPath === '/blocked/threads' || currentPath === '/blocked/answers' || currentPath === '/blocked/articles') ? 'selected' : 'not-selected'}
				>
					{m.admin_blocked_TAA()}
				</a>
			</div>
			<hr class="separator h-full w-px border-0 bg-neutral-300" />
		</div>
		<div class="size-full py-10">
			{@render children()}
		</div>
	</div>
</div>

<style>
	.admin-panel {
		grid-template-rows: auto;
		grid-template-columns: auto 1fr;
	}

	.selected {
		background-color: #007bff;
		color: white;
	}

	.not-selected {
		transition:
			background-color 0.3s,
			color 0.3s,
			border-color 0.3s;
	}

	.not-selected:hover {
		background-color: #e0e0e0;
	}

	@media (prefers-color-scheme: dark) {
        .selected {
            background-color: #0ea5e9; /* sky-500 */
        }

        .not-selected {
            color: #9ca3af; /* gray-400 */
        }

        .not-selected:hover {
            background-color: #334155; /* slate-700 */
            color: #f3f4f6; /* gray-100 */
        }

        .separator {
            background-color: #475569 !important; /* slate-600 */
        }
    }
</style>
