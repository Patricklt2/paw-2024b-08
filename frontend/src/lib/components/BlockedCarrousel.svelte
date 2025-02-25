<script lang="ts">
	import Pagination from '$lib/components/Pagination.svelte';
	import * as API from '$lib/types/api';
	import { request } from '$lib/modules/api.svelte';
	import Toast from '$lib/components/Toast.svelte';
	import * as m from '$lib/paraglide/messages.js';
	import BlockedContent from '$lib/components/BlockedContent.svelte';

    interface Props {
        contentType?: string;
    }

    let {contentType }: Props = $props();
</script>

<div class="mb-3 flex h-full w-full flex-col gap-y-2 pl-6">
	<Pagination href={`/api/v1/reports/${contentType}` as API.ResourceLink} status="approved" auth>
		{#snippet loading()}
			{#each { length: 5 }}
				<h1>{m.loading()}</h1>
			{/each}
		{/snippet}

		{#snippet children(resource)}
			{#await request<API.Report>(resource)}
				<h1>{m.loading()}</h1>
			{:then report}
				<BlockedContent {report} />
			{:catch error}
				<Toast message={error.message} --bg-color="red" --color="black" />
			{/await}
		{/snippet}
	</Pagination>
</div>
