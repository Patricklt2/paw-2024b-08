<script lang="ts">
	import type { PageProps } from './$types';
	import type * as API from '$lib/types/api';

	import Pagination from '$lib/components/Pagination.svelte';
	import Thread from '$lib/components/Thread.svelte';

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

<div class="flex size-full dark:text-gray-200">
	<div class="flex w-1/5 justify-center px-8">
		<fieldset
            class="flex h-fit w-full flex-col items-stretch overflow-hidden rounded-2xl shadow-lg dark:shadow-black/20"
        >
            <h3 class="bg-sky-800 py-3 text-center text-lg font-bold text-white dark:bg-sky-900">
                {m.landing_order()}
            </h3>
            
            <div class="flex flex-col bg-white p-2 dark:bg-slate-800">
                {#each orders as [value, text], id (id)}
                    <a 
                        href="{page.url.pathname}?order={value}" 
                        class="group relative w-full"
                    >
                        <input 
                            type="radio" 
                            {value} 
                            id="r{id}" 
                            name="order" 
                            bind:group={order} 
                            class="sr-only" 
                        />
                        
                        <label 
                            for="r{id}" 
                            class="flex cursor-pointer items-center justify-between rounded-xl px-4 py-2.5 text-sm font-semibold transition-all
                                {order === value 
                                    ? 'bg-sky-50 text-sky-800 dark:bg-sky-900/40 dark:text-sky-300' 
                                    : 'text-slate-600 hover:bg-slate-50 dark:text-slate-400 dark:hover:bg-slate-700/50 dark:hover:text-slate-200'}"
                        >
                            {text}
                            
                            {#if order === value}
                                <div class="size-2 rounded-full bg-sky-600 dark:bg-sky-400"></div>
                            {/if}
                        </label>
                    </a>
                {/each}
            </div>
        </fieldset>
	</div>
	<div class="flex w-3/5 flex-col gap-4 *:h-auto">
		<Pagination href={data.community.links.threads} type="thread" params={{ order }} preserved>
			{#snippet loading()}
				{#each { length: 5 }}
					<Thread preview />
				{/each}
			{/snippet}

			{#snippet children(thread: API.Thread)}
				<Thread {thread} preview />
				<!-- <Toast message={error.message} --bg-color="red" --color="black" /> -->
			{/snippet}
		</Pagination>
	</div>
	<div class="flex h-fit w-1/5 flex-col items-center gap-4 px-8">
		<a
			href="{base}/create/thread?community={data.community.name}"
			class="w-full cursor-pointer rounded-full bg-sky-800 px-4 py-2 text-xl font-extrabold text-white transition-colors hover:bg-sky-700 dark:bg-sky-700 dark:hover:bg-sky-600"
		>
			{m.landing_ask()}
		</a>
	</div>
</div>
