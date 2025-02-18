<script lang="ts">
	import type { Snippet } from 'svelte';
	import { page } from '$app/state';
	import type { LayoutData } from './$types';
	import * as m from '$lib/paraglide/messages.js';
	import { base } from '$app/paths';

	let { data, children }: { data: LayoutData; children: Snippet } = $props();

	let currentPath = $derived(page.url.pathname.split('/admin')[1]);
</script>

<div class="flex size-full flex-col pt-4 pr-4 pl-4">
	<h1 class="text-3xl font-bold">{m.admin_title()}</h1>
	<div class="admin-panel grid size-full items-center justify-center gap-x-16">
		<div class="admin-panel grid size-full gap-x-6">
			<div class="flex size-full flex-col gap-y-2 pt-12 text-left text-lg font-bold *:h-fit *:w-full *:rounded-lg *:py-1.5 *:px-2 min-w-64">
				<a
					href="{base}/admin/users"
					class={currentPath === '/users' ? 'bg-blue-500 text-white' : 'bg-none transition-colors hover:bg-gray-300'}
				>
					{m.admin_users()}
				</a>

				<a
					href="{base}/admin/blockedUsers"
					class={currentPath === '/blockedUsers' ? 'bg-blue-500 text-white' : 'bg-none transition-colors hover:bg-gray-300'}
				>
					{m.admin_blocked_U()}
				</a>

				<a
					href="{base}/admin/reports/threads"
					class={currentPath.split('/')[0] === 'reports' ? 'bg-blue-500 text-white' : 'bg-none transition-colors hover:bg-gray-300'}
				>
					{m.admin_reports()}
				</a>

				<a
					href="{base}/admin/blocked/threads"
					class={currentPath.split('/')[0] === 'blocked' ? 'bg-blue-500 text-white' : 'bg-none transition-colors hover:bg-gray-300'}
				>
					{m.admin_blocked_TAA()}
				</a>
			</div>
			<hr class="h-full w-0.25 border-0 bg-neutral-300" />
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
</style>
