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
	class="flex h-full w-[95%] flex-col items-center justify-center rounded-4xl bg-white shadow-md"
>
	<div class="flex flex-col">
		<form {onsubmit}>
			<input type="text" name="name" placeholder="Name" required value={form()?.name ?? ''} />
			<button type="submit">Submit</button>
		</form>
		<div class="flex flex-col">
			{#if form()}
				{#each form()?.users ?? [] as resource}
					{#await request<API.User>(resource)}
						<UserBox position="right" />
					{:then user}
						<UserBox {user} position="right" />
					{/await}
				{:else}
					<h1>No se encontraron usuarios!</h1>
				{/each}
			{:else}
				<Pagination href={'/api/v1/admins/users/' as API.ResourceLink}>
					{#snippet loading()}
						{#each { length: 5 }}
							<UserBox position="right" />
						{/each}
					{/snippet}

					{#snippet children(resource)}
						{#await request<API.User>(resource)}
							<UserBox position="right" />
						{:then user}
							<UserBox {user} position="right" />
						{:catch error}
							<Toast message={error.message} --bg-color="red" --color="black" />
						{/await}
					{/snippet}
				</Pagination>
			{/if}
		</div>
	</div>
</div>
