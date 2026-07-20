<script lang="ts">
	import type * as API from '$lib/types/api';

	import Pagination from '$lib/components/Pagination.svelte';
	import Thread from '$lib/components/Thread.svelte';
	import Toast from '$lib/components/Toast.svelte';
	import UserBox from '$lib/components/UserBox.svelte';
	import Tag from '$lib/components/Tag.svelte';

	import { request } from '$lib/modules/api.svelte';
	import { page } from '$app/state';
	import { base } from '$app/paths';

	import * as m from '$lib/paraglide/messages';

	const orders = [
		['trending', m.landing_order_trending()],
		['newer', m.landing_order_latest()],
		['older', m.landing_order_oldest()],
		['most_answers', m.landing_order_most_answers()],
		['least_answers', m.landing_order_least_answers()]
	] as const;

	let order = $derived(page.url.searchParams.get('order') ?? orders[0][0]);
</script>

<div class="flex size-full justify-center py-8 dark:text-gray-200">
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
                        class="group relative"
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
                            class="flex cursor-pointer items-center justify-between rounded-xl px-4 py-2.5 text-sm font-medium transition-all
                                {order === value 
                                    ? 'bg-sky-50 text-sky-800 dark:bg-sky-900/30 dark:text-sky-300' 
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
	<div class="flex w-3/5 flex-col gap-4">
		<Pagination href="/api/threads/" type="thread" params={{ order }} preserved>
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
			href="{base}/create/thread"
			class="w-full cursor-pointer rounded-full bg-sky-800 px-4 py-2 text-xl font-extrabold text-white transition-colors hover:bg-sky-700"
		>
			{m.landing_ask()}
		</a>
		<div
			class="flex h-1/3 w-full flex-col items-stretch overflow-hidden rounded-2xl shadow-lg dark:shadow-black/20 *:w-full"
		>
			<h3 class="w-fit bg-sky-800 py-2 text-center text-xl font-bold text-white dark:bg-sky-900">
				{m.landing_tags_trending()}
			</h3>
			<div class="flex min-h-16 flex-wrap gap-2 bg-white p-4 dark:bg-slate-800">
				{#await request<API.Paginated<API.Tag>>( '/api/tags/?trending=1' as API.ResourceLink, { type: 'tag', subtype: 'list' } )}
					{#each { length: 10 }}
						<Tag />
					{/each}
				{:then { results: tags }}
					{#each tags as tag (tag)}
						<Tag {tag} />
					{/each}
				{:catch}
					{#each { length: 10 }}
						<Tag />
					{/each}
				{/await}
			</div>
		</div>
		<div
			class="flex h-1/3 w-full flex-col items-stretch overflow-hidden rounded-2xl shadow-lg dark:shadow-black/20 *:w-full"
		>
			<h3 class="w-fit bg-sky-800 py-2 text-center text-xl font-bold text-white dark:bg-sky-900">
				{m.landing_users_top()}
			</h3>
			<div class="flex min-h-16 flex-col-reverse gap-px bg-slate-400 dark:bg-slate-700">
				{#snippet user(user?: API.User)}
					<!-- This is a front-end URL, not an API request, hence can't use self -->
					{@const href = user ? `${base}/user/${user.username}` : '#'}
					<a {href} class="flex w-full justify-center bg-white py-2 transition-colors hover:bg-gray-50 dark:bg-slate-800 dark:hover:bg-slate-700 *:w-fit">
						<UserBox {user} position="right" />
					</a>
				{/snippet}

				{#await request<API.Paginated<API.User>>( '/api/users/?top=3', { type: 'user', subtype: 'list' } )}
					{#each { length: 3 }}
						{@render user()}
					{/each}
				{:then { results: users }}
					{#each users as u (u.username)}
						{@render user(u)}
					{/each}
				{:catch}
					{#each { length: 3 }}
						{@render user()}
					{/each}
				{/await}
			</div>
		</div>
	</div>
</div>

{#if page.url.searchParams.has('created')}
	<Toast message={m.landing_toast_signup()} --bg-color="#1D4ED8" --color="white" />
{/if}

{#if page.url.searchParams.has('verified')}
	<Toast message={m.landing_toast_verified()} --bg-color="#16A34A" --color="white" />
{/if}

{#if page.url.searchParams.has('deleted')}
	<Toast message={m.landing_toast_deleted()} --bg-color="#1D4ED8" --color="white" />
{/if}
