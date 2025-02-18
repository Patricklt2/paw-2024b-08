<script lang="ts">
	import { base } from '$app/paths';
	import type { PageData } from './$types';
	import { form, onsubmit } from './form.svelte';
	import { page } from '$app/state';
	import UserBox from '$lib/components/UserBox.svelte';
	import { request } from '$lib/modules/api.svelte';
	import * as API from '$lib/types/api';
	import Pagination from '$lib/components/Pagination.svelte';
	import Toast from '$lib/components/Toast.svelte';
</script>

<div
	class="flex h-full w-[95%] flex-col items-center justify-center rounded-4xl bg-white shadow-lg"
>
	<div class="flex size-full flex-col gap-y-4 p-4">
		<form {onsubmit} class="flex items-center gap-x-2">
			<input
				type="text"
				name="name"
				placeholder="Search username..."
				required
				value={form()?.name ?? ''}
				class="h-fit w-1/5 rounded-full border-2 border-gray-300 bg-white px-3 py-1"
			/>
			<button
				type="submit"
				class="flex h-fit w-12 cursor-pointer items-center justify-center rounded-full
					bg-sky-950 px-10 py-0.5 font-bold text-white transition-colors hover:bg-blue-500">Search</button
			>
			{#if form()}
				<button
					type="button"
					onclick={() => window.location.reload()}
					class="flex h-fit w-12 cursor-pointer items-center justify-center rounded-full
						bg-sky-950 px-10 py-0.5 font-bold text-white transition-colors hover:bg-blue-500">Reset</button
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
						<UserBox {user} position="right" subtitle="Rank: {user.rank.toString()}" />
						<hr class="h-0.5 w-full border-0 bg-gray-300" />
					{/await}
				{:else}
					<h1>No se encontraron usuarios!</h1>
				{/each}
			{:else}
				<Pagination href={'/api/v1/admins/users/' as API.ResourceLink} limit={5}>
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
							<div class="flex">
								<UserBox {user} position="right" subtitle="Rank: {user.rank.toString()}" />
								<div class="flex justify-center items-center">
									<h1>Roles and stuff</h1>
								</div>
								<div class="flex w-2/5 items-center justify-center gap-x-6">
									<a>reportes</a>
									<a>bloquear</a>
									<a>hacer admin</a>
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
