<script lang="ts">
	import { base } from '$app/paths';
	import { form, onsubmit } from './form.svelte';
	import UserBox from '$lib/components/UserBox.svelte';
	import { ApiError, patch, request } from '$lib/modules/api.svelte';
	import * as API from '$lib/types/api';
	import Pagination from '$lib/components/Pagination.svelte';
	import Toast from '$lib/components/Toast.svelte';
	import { fail } from '@sveltejs/kit';
	import type { ResourceLink } from '$lib/types/api';
	import * as m from '$lib/paraglide/messages.js';

	async function toggleBlock(user: API.User) {
		try {
			const response = await patch(
				`/api/v1/admins/users/${user.email.split('@')[0]}/block` as ResourceLink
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

	async function toggleAdmin(user: API.User) {
		try {
			const response = await patch(
				`/api/v1/admins/users/${user.email.split('@')[0]}/admin` as ResourceLink
			);

			return {
				...user,
				roles: user.roles.includes('ADMIN')
					? user.roles.filter((role) => role !== 'ADMIN')
					: [...user.roles, 'ADMIN']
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
	<div class="flex size-full flex-col gap-y-3 p-4">
		<form {onsubmit} class="flex items-center gap-x-2">
			<input
				type="text"
				name="name"
				placeholder={m.admin_search_users()}
				required
				value={form()?.name ?? ''}
				class="h-fit w-1/5 rounded-full border-2 border-gray-300 bg-white px-3 py-1"
			/>
			<button
				type="submit"
				class="flex h-fit w-12 cursor-pointer items-center justify-center rounded-full
					bg-sky-950 px-10 py-0.5 font-bold text-white transition-colors hover:bg-blue-500"
				>{m.admin_search_button()}</button
			>
			{#if form()}
				<button
					type="button"
					onclick={() => window.location.reload()}
					class="flex h-fit w-12 cursor-pointer items-center justify-center rounded-full
						bg-sky-950 px-10 py-0.5 font-bold text-white transition-colors hover:bg-blue-500"
					>{m.admin_reset_button()}</button
				>
			{/if}
		</form>
		<div class="flex flex-col gap-y-2">
			{#if form()}
				{#each form()?.users ?? [] as resource}
					{#await request<API.User>(resource)}
						<UserBox position="right" />
						<hr class="h-0.5 w-full border-0 bg-gray-300" />
					{:then user}
						<div class="panel-items grid">
							<UserBox
								{user}
								position="right"
								subtitle="{m.admin_rank()}: {user.rank.toString()}"
							/>
							<div class="relative flex w-full items-center justify-center *:font-bold">
								{#if user.roles.includes('BLOCKED')}
									<h1 class="text-md absolute left-0 text-red-700">{m.admin_status_blocked()}</h1>
								{/if}

								{#if user.roles.includes('ADMIN')}
									<div
										class="absolute left-1/2 flex -translate-x-1/2 transform items-center justify-center gap-x-2 text-lg text-slate-900"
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
								<a
									href="{base}/admin/{user.email.split('@')[0]}/reports/threads"
									class="bg-neutral-500 hover:bg-neutral-600">{m.admin_reports_button()}</a
								>
								<button
									type="button"
									onclick={() => toggleBlock(user)}
									class={user.roles.includes('BLOCKED')
										? 'bg-green-600 hover:bg-green-700'
										: 'bg-red-700 hover:bg-red-800'}
								>
									{user.roles.includes('BLOCKED')
										? `${m.admin_unblock_button()}`
										: `${m.admin_block_button()}`}
								</button>
								<button
									type="button"
									onclick={() => toggleAdmin(user)}
									class={user.roles.includes('ADMIN')
										? 'bg-amber-600 hover:bg-amber-700'
										: 'bg-blue-600 hover:bg-blue-700'}
								>
									{user.roles.includes('ADMIN')
										? `${m.admin_unadmin_button()}`
										: `${m.admin_admin_button()}`}
								</button>
							</div>
						</div>
						<hr class="h-0.5 w-full border-0 bg-gray-300" />
					{/await}
				{:else}
					<h1>{m.admin_no_users()}</h1>
				{/each}
			{:else}
				<Pagination href={'/api/v1/admins/users/' as API.ResourceLink} limit={15} filter={['blocked']}>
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
								<UserBox
									{user}
									position="right"
									subtitle="{m.admin_rank()}: {user.rank.toString()}"
								/>
								<div class="relative flex w-full items-center justify-center *:font-bold">
									{#if user.roles.includes('BLOCKED')}
										<h1 class="text-md absolute left-0 text-red-700">{m.admin_status_blocked()}</h1>
									{/if}

									{#if user.roles.includes('ADMIN')}
										<div
											class="absolute left-1/2 flex -translate-x-1/2 transform items-center justify-center gap-x-2 text-lg text-slate-900"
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
									<a
										href="{base}/admin/{user.email.split('@')[0]}/reports/threads"
										class="bg-neutral-500 hover:bg-neutral-600">{m.admin_reports_button()}</a
									>
									<button
										type="button"
										onclick={() => toggleBlock(user)}
										class={user.roles.includes('BLOCKED')
											? 'bg-green-600 hover:bg-green-700'
											: 'bg-red-700 hover:bg-red-800'}
									>
										{user.roles.includes('BLOCKED')
											? `${m.admin_unblock_button()}`
											: `${m.admin_block_button()}`}
									</button>
									<button
										type="button"
										onclick={() => toggleAdmin(user)}
										class={user.roles.includes('ADMIN')
											? 'bg-amber-600 hover:bg-amber-700'
											: 'bg-blue-600 hover:bg-blue-700'}
									>
										{user.roles.includes('ADMIN')
											? `${m.admin_unadmin_button()}`
											: `${m.admin_admin_button()}`}
									</button>
								</div>
							</div>
							<hr class="h-0.5 w-full border-0 bg-gray-300" />
						{:catch error}
							<Toast message={error.message} --bg-color="red" --color="black" />
						{/await}
					{/snippet}
				</Pagination>
			{/if}
		</div>
	</div>
</div>

<style>
	.panel-items {
		grid-template-rows: auto;
		grid-template-columns: 20% 1fr 40%;
	}
</style>
