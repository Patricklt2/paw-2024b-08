<script lang="ts">
	import type * as API from '$lib/types/api';

	import Pagination from '$lib/components/Pagination.svelte';
	import UserBox from '$lib/components/UserBox.svelte';

	import { ApiError, patch } from '$lib/modules/api.svelte';
	import { fail } from '@sveltejs/kit';

	import * as m from '$lib/paraglide/messages.js';

	async function toggleBlock(user: API.User) {
		const blocked = user.blocked;

		const role = new FormData();
		role.append('blocked', (!blocked).toString());

		try {
			user.blocked = !blocked;
			await patch(user.links.self, role);
			return user;
		} catch (e) {
			user.blocked = blocked;

			if (e instanceof ApiError) {
				return fail(e.status, { status: e.status });
			}

			return fail(500, { status: 500 });
		}
	}
</script>

<div
	class="flex h-full w-[95%] flex-col items-center justify-center rounded-4xl bg-white shadow-lg dark:bg-slate-800 dark:shadow-black/20 dark:text-gray-200"
>
	<div class="flex w-full items-center justify-start p-4">
		<h1 class="text-2xl font-bold text-black dark:text-white">{m.admin_blocked_U()}</h1>
	</div>
	<div class="flex size-full flex-col gap-y-1 p-4">
		<Pagination href="/api/users/" type="user" params={{ filter: 'blocked' }} auth preserved>
			{#snippet loading()}
				{#each { length: 5 }}
					<UserBox position="right" />
					<hr class="separator h-0.5 w-full border-0 bg-gray-300" />
				{/each}
			{/snippet}

			{#snippet children(user: API.User)}
				<div class="panel-items grid">
					<UserBox {user} position="right" subtitle="{m.admin_rank()}: {user.rank.toString()}" />
					<div
						class="*:text-md flex w-full items-center justify-end gap-x-4 text-center *:h-fit *:w-1/7 *:cursor-pointer *:rounded-lg *:py-0.5 *:text-white *:transition-colors"
					>
						<button
							type="button"
							onclick={() => toggleBlock(user)}
							class={{
								'bg-emerald-600 text-white hover:bg-emerald-700 dark:bg-emerald-500/20 dark:text-emerald-400 dark:hover:bg-emerald-500/50 dark:hover:text-white' : user.blocked,
								'bg-red-600 text-white hover:bg-red-700 dark:bg-rose-500/20 dark:text-rose-400 dark:hover:bg-rose-500/50 dark:hover:text-white': !user.blocked
							}}
						>
							{user.blocked ? m.admin_unblock_button() : m.admin_block_button()}
						</button>
					</div>
				</div>
				<hr class="separator h-0.5 w-full border-0 bg-gray-300" />
				<!-- <Toast message={error.message} --bg-color="red" --color="black" /> -->
			{/snippet}
		</Pagination>
	</div>
</div>

<style>
	.panel-items {
		grid-template-rows: auto;
		grid-template-columns: 20% 1fr;
	}

	@media (prefers-color-scheme: dark) {
        .separator {
            background-color: #334155 !important; /* slate-700 */
        }
    }
</style>
