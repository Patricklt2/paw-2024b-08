<script lang="ts">
	import type * as API from '$lib/types/api';

	import Toast from '$lib/components/Toast.svelte';
	import Community from '$lib/components/Community.svelte';
	import Pagination from '$lib/components/Pagination.svelte';

	import { request } from '$lib/modules/api.svelte';
</script>

<div class="flex w-full justify-center py-8">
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
</div>
