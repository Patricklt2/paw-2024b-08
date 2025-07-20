<script lang="ts">
	import type { PageProps } from './$types';
	import type * as API from '$lib/types/api';

	import Pagination from '$lib/components/Pagination.svelte';
	import Thread from '$lib/components/Thread.svelte';
	import Toast from '$lib/components/Toast.svelte';

	import { request } from '$lib/modules/api.svelte';
	import { base } from '$app/paths';
	import { page } from '$app/state';

	import * as m from '$lib/paraglide/messages';

	let { data }: PageProps = $props();

	const orders = [
		['trending', m.landing_order_trending()],
		['newer', m.landing_order_latest()],
		['older', m.landing_order_oldest()],
		['most_answers', m.landing_order_most_answers()],
		['least_answers', m.landing_order_least_answers()]
	] as const;

	let order = $derived(page.url.searchParams.get('order') ?? orders[0][0]);
</script>

<div class="flex size-full">
	<div class="flex w-1/5 justify-center px-8">
		<fieldset
			class="flex h-fit w-full flex-col items-stretch overflow-hidden rounded-2xl shadow-lg *:w-full"
		>
			<h3 class="w-fit bg-sky-800 py-2 text-center text-xl font-bold text-white">
				{m.landing_order()}
			</h3>
			<div class="flex min-h-16 flex-wrap gap-2 bg-white p-4">
				{#each orders as [value, text], id}
					<a href="{page.url.pathname}?order={value}" class="*:cursor-pointer">
						<label for="r{id}">
							<input type="radio" {value} id="r{id}" name="order" bind:group={order} />
							{text}
						</label>
					</a>
				{/each}
			</div>
		</fieldset>
	</div>
	<div class="flex w-3/5 flex-col gap-4 *:h-auto">
		{#key order}
			<Pagination href="/api/communities/{data.community.name}/threads" {order}>
				{#snippet loading()}
					{#each { length: 5 }}
						<Thread preview />
					{/each}
				{/snippet}

				{#snippet children(resource)}
					{#await request<API.Thread>(resource)}
						<Thread preview />
					{:then thread}
						<Thread {thread} preview />
					{:catch error}
						<Toast message={error.message} --bg-color="red" --color="black" />
					{/await}
				{/snippet}
			</Pagination>
		{/key}
	</div>
	<div class="flex h-fit w-1/5 flex-col items-center gap-4 px-8">
		<a
			href="{base}/create/thread?community={data.community.name}"
			class="w-full cursor-pointer rounded-full bg-sky-800 px-4 py-2 text-xl font-extrabold text-white transition-colors hover:bg-sky-700"
		>
			{m.landing_ask()}
		</a>
	</div>
</div>
