<script lang="ts">
	import Pagination from '$lib/components/Pagination.svelte';
	import Toast from '$lib/components/Toast.svelte';
	import UserBox from '$lib/components/UserBox.svelte';
	import { ApiError, patch, request } from '$lib/modules/api.svelte';
	import * as API from '$lib/types/api';
	import * as m from '$lib/paraglide/messages.js';
	import { fail } from '@sveltejs/kit';

	async function toggleBlock(user: API.User) {
		try {
			const response = await patch(
				`/api/v1/admins/users/${user.email.split('@')[0]}/block` as API.ResourceLink
			);

			return {
				...user,
				roles: user.roles.includes('BLOCKED')
					? user.roles.filter((role) => role !== 'BLOCKED')
					: [...user.roles, 'BLOCKED']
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
		<Pagination
			href={'/api/v1/admins/users/' as API.ResourceLink}
			limit={15}
			filter={['blocked']}
			auth
		>
			{#snippet loading()}
				{#each { length: 5 }}
					<UserBox position="right" />
					<hr class="h-0.5 w-full border-0 bg-gray-300" />
				{/each}
			{/snippet}

			{#snippet children(resource)}
				{#await request<API.User>(resource)}
					<UserBox position="right" />
					<hr class="h-0.5 w-full border-0 bg-gray-300" />
				{:then user}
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
				{:catch error}
					<Toast message={error.message} --bg-color="red" --color="black" />
				{/await}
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
