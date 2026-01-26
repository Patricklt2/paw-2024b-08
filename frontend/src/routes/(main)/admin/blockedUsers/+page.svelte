<script lang="ts">
	import type * as API from '$lib/types/api';

	import Pagination from '$lib/components/Pagination.svelte';
	import UserBox from '$lib/components/UserBox.svelte';

	import { ApiError, patch } from '$lib/modules/api.svelte';
	import { fail } from '@sveltejs/kit';

	import * as m from '$lib/paraglide/messages.js';

	async function toggleBlock(user: API.FullUser) {
		const blocked = user.roles.includes('BLOCKED');

		const role = new FormData();
		role.append('role', blocked ? 'unblock' : 'block');

		try {
			await patch(`/api/users/${user.email.split('@')[0]}`, role);

			return {
				...user,
				roles: (blocked
					? user.roles.filter((role) => role !== 'BLOCKED')
					: [...user.roles, 'BLOCKED']) satisfies API.Roles[]
			};
		} catch (e) {
			if (e instanceof ApiError) {
				return fail(e.status, { status: e.status });
			}
			return fail(500, { status: 500 });
		}
	}
</script>

<div
	class="flex h-full w-[95%] flex-col items-center justify-center rounded-4xl bg-white shadow-lg"
>
	<div class="flex w-full items-center justify-start p-4">
		<h1 class="text-2xl font-bold text-black">{m.admin_blocked_U()}</h1>
	</div>
	<div class="flex size-full flex-col gap-y-1 p-4">
		<Pagination href="/api/users/" limit={15} filter={['blocked']} auth preserved>
			{#snippet loading()}
				{#each { length: 5 }}
					<UserBox position="right" />
					<hr class="h-0.5 w-full border-0 bg-gray-300" />
				{/each}
			{/snippet}

			{#snippet children(user: API.FullUser)}
				<div class="panel-items grid">
					<UserBox {user} position="right" subtitle="{m.admin_rank()}: {user.rank.toString()}" />
					<div
						class="*:text-md flex w-full items-center justify-end gap-x-4 text-center *:h-fit *:w-1/7 *:cursor-pointer *:rounded-lg *:py-0.5 *:text-white *:transition-colors"
					>
						<button
							type="button"
							onclick={() => toggleBlock(user)}
							class="bg-green-600 hover:bg-green-700"
						>
							{m.admin_unblock_button()}
						</button>
					</div>
				</div>
				<hr class="h-0.5 w-full border-0 bg-gray-300" />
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
</style>
