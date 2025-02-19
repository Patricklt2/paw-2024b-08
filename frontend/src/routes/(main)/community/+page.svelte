<script lang="ts">
	import type * as API from '$lib/types/api';

	import Toast from '$lib/components/Toast.svelte';
	import Community from '$lib/components/Community.svelte';
	import Pagination from '$lib/components/Pagination.svelte';

	import { current_user, request } from '$lib/modules/api.svelte';
	import { base } from '$app/paths';

	import * as m from '$lib/paraglide/messages';
</script>

<div class="flex w-full justify-center py-8">
	<div class="w-1/6"></div>
	<div class="flex w-2/3 flex-col items-center gap-4">
		<Pagination href="/api/v1/communities/">
			{#snippet loading()}
				{#each { length: 10 }}
					<div class="h-[20vh] w-full">
						<Community />
					</div>
				{/each}
			{/snippet}

			{#snippet children(resource)}
				{#await request<API.Community>(resource)}
					<div class="h-[20vh] w-full">
						<Community />
					</div>
				{:then community}
					<div class="h-[20vh] w-full">
						<Community {community} linked />
					</div>
				{:catch error}
					<Toast message={error.message} --bg-color="red" --color="black" />
				{/await}
			{/snippet}
		</Pagination>
	</div>
	<div class="flex h-fit w-1/6 flex-col items-center gap-4 px-8">
		{#await current_user() then user}
			{#if user?.roles.includes('ADMIN')}
				<a
					href="{base}/create/community"
					class="w-full cursor-pointer rounded-full bg-sky-800 px-4 py-2 text-xl font-extrabold text-white transition-colors hover:bg-sky-700"
				>
					{m.community_create()}
				</a>
			{/if}
		{/await}
	</div>
</div>
