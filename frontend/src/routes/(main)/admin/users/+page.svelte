<script lang="ts">
	import type * as API from '$lib/types/api';
	import { page } from '$app/state';
	import { goto } from '$app/navigation';

	import UserBox from '$lib/components/UserBox.svelte';
	import Pagination from '$lib/components/Pagination.svelte';

	import { fail } from '@sveltejs/kit';
	import { ApiError, patch } from '$lib/modules/api.svelte';
	import { form, onsubmit, reset } from './form.svelte';

	import * as m from '$lib/paraglide/messages.js';

	let { data } = $props();

	const isRoot = $derived(
		data.user?.roles.includes('ROOT_ADMIN')
	);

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

	async function toggleAdmin(user: API.User) {
		const admin = user.admin;

		const role = new FormData();
		role.append('admin', (!admin).toString());

		try {
			user.admin = !admin;
			await patch(user.links.self, role);
			return user;
		} catch (e) {
			user.admin = admin;

			if (e instanceof ApiError) {
				return fail(e.status, { status: e.status });
			}

			return fail(500, { status: 500 });
		}
	}

	const searchName = $derived(page.url.searchParams.get('search') ?? '');
</script>

{#snippet userRow(user: API.User)}
	<div class="panel-items grid">
		<UserBox {user} position="right" subtitle="{m.admin_rank()}: {user.rank.toString()}" />

		<div class="relative flex w-full items-center justify-center *:font-bold">
			{#if user.blocked}
				<h1 class="text-md absolute left-0 text-red-700 dark:text-red-400">{m.admin_status_blocked()}</h1>
			{/if}

			{#if user.admin}
				<div
					class="absolute left-1/2 flex -translate-x-1/2 transform items-center justify-center gap-x-2 text-lg text-slate-900 dark:text-gray-200"
				>
					<h1>{m.admin_status_admin()}</h1>
					<svg
						xmlns="http://www.w3.org/2000/svg"
						fill="none"
						viewBox="0 0 24 24"
						stroke-width="1.5"
						stroke="currentColor"
						class="size-6"
					>
						<path
							stroke-linecap="round"
							stroke-linejoin="round"
							d="M9 12.75 11.25 15 15 9.75m-3-7.036A11.959 11.959 0 0 1 3.598 6 11.99 11.99 0 0 0 3 9.749c0 5.592 3.824 10.29 9 11.623 5.176-1.332 9-6.03 9-11.622 0-1.31-.21-2.571-.598-3.751h-.152c-3.196 0-6.1-1.248-8.25-3.285Z"
						/>
					</svg>
				</div>
			{/if}
		</div>

		<div
			class="*:text-md flex w-full items-center justify-center gap-x-4 text-center *:h-fit *:w-2/7 *:cursor-pointer *:rounded-lg *:py-0.5 *:text-white *:transition-colors"
		>
			<button
				type="button"
				onclick={() => toggleBlock(user)}
				class={user.blocked ? 'bg-emerald-600 text-white hover:bg-emerald-700 dark:bg-emerald-500/20 dark:text-emerald-400 dark:hover:bg-emerald-500/50 dark:hover:text-white' 
            : 'bg-red-600 text-white hover:bg-red-700 dark:bg-rose-500/20 dark:text-rose-400 dark:hover:bg-rose-500/50 dark:hover:text-white'}
			>
				{user.blocked ? m.admin_unblock_button() : m.admin_block_button()}
			</button>
			{#if isRoot}
				<button
					type="button"
					onclick={() => toggleAdmin(user)}
					class={user.admin ? 'bg-amber-500 text-white hover:bg-amber-600 dark:bg-amber-500/20 dark:text-amber-400 dark:hover:bg-amber-500/50 dark:hover:text-white' 
                : 'bg-blue-600 text-white hover:bg-blue-700 dark:bg-sky-500/20 dark:text-sky-400 dark:hover:bg-sky-500/50 dark:hover:text-white'}
				>
					{user.admin ? m.admin_unadmin_button() : m.admin_admin_button()}
				</button>
			{/if}
		</div>
	</div>
	<hr class="separator h-0.5 w-full border-0 bg-gray-300" />
{/snippet}

{#snippet loadingState()}
	{#each { length: 5 }}
		<UserBox position="right" />
		<hr class="h-0.5 w-full border-0 bg-gray-300" />
	{/each}
{/snippet}

<div
	class="flex h-full w-[95%] flex-col items-center justify-center rounded-4xl bg-white shadow-lg dark:bg-slate-800 dark:shadow-black/20"
>
	<div class="flex size-full flex-col gap-y-3 p-4">
		<!-- svelte-ignore component_name_lowercase -->
		<form {onsubmit} class="flex items-center gap-x-2">
			<input
				type="text"
				name="search"
				placeholder={m.admin_search_users()}
				required
				value={searchName}
				class="input-search h-fit w-1/5 rounded-full border-2 border-gray-300 bg-white px-3 py-1 dark:bg-slate-700 dark:text-white"
			/>
			<button
				type="submit"
				class="flex h-fit w-12 cursor-pointer items-center justify-center rounded-full
					bg-sky-950 dark:bg-sky-800 px-10 py-0.5 font-bold text-white dark:text-gray-300
					transition-colors hover:bg-blue-500 dark:hover:bg-sky-900">{m.admin_search_button()}</button
			>
			{#if searchName}
				<button
					type="button"
					onclick={() => (reset(), goto(page.url.pathname))}
					class="flex h-fit w-fit cursor-pointer items-center justify-center rounded-full
						bg-sky-950 dark:bg-sky-800 px-5 py-0.5 font-bold text-white dark:text-gray-300 
						transition-colors hover:bg-blue-500 dark:hover:bg-sky-900"
				>
					{m.admin_reset_button()}
				</button>
			{/if}
		</form>

		<div class="flex flex-col gap-y-2">
			<Pagination
				href="/api/users/"
				type="user"
				auth
				preserved
				params={{ search: searchName, limit: 20 }}
				children={userRow}
				loading={loadingState}
			/>
		</div>
	</div>
</div>

<style>
	.panel-items {
		grid-template-rows: auto;
		grid-template-columns: 20% 1fr 40%;
	}

	@media (prefers-color-scheme: dark) {
        .separator {
            background-color: #334155; /* slate-700 */
        }

        .input-search {
            border-color: #475569; /* slate-600 */
        }
    }
</style>
