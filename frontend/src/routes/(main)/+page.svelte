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
</script>

<div class="flex size-full justify-center py-8">
	<div class="w-1/5">
		<!-- TBD order by -->
	</div>
	<div class="flex w-3/5 flex-col gap-4">
		<Pagination href="/api/v1/threads/">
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
	</div>
	<div class="flex h-fit w-1/5 flex-col items-center gap-4 px-8">
		<div
			class="flex h-1/3 w-full flex-col items-stretch overflow-hidden rounded-2xl shadow-lg *:w-full"
		>
			<h3 class="w-fit bg-sky-800 py-2 text-center text-xl font-bold text-white">
				{m.landing_tags_trending()}
			</h3>
			<div class="flex min-h-16 flex-wrap gap-2 bg-white p-4">
				{#await request<{ results: string[] }>('/api/v1/tags/trending' as API.ResourceLink)}
					{#each { length: 10 }}
						<Tag />
					{/each}
				{:then tags}
					{#each tags.results as tag}
						<Tag {tag} />
					{/each}
				{:catch e}
					{#each { length: 10 }}
						<Tag />
					{/each}
				{/await}
			</div>
		</div>
		<div
			class="flex h-1/3 w-full flex-col items-stretch overflow-hidden rounded-2xl shadow-lg *:w-full"
		>
			<h3 class="w-fit bg-sky-800 py-2 text-center text-xl font-bold text-white">
				{m.landing_users_top()}
			</h3>
			<div class="flex min-h-16 flex-col-reverse gap-[1px] bg-slate-400">
				{#snippet user(user?: API.User)}
					{@const href = user ? `${base}/user/${user.email.split('@')[0]}` : '#'}
					<a {href} class="flex w-full justify-center bg-white py-2 *:w-fit">
						<UserBox {user} position="right" />
					</a>
				{/snippet}

				{#await request<{ results: API.ResourceLink<'users'>[] }>('/api/v1/users/')}
					{#each { length: 3 }}
						{@render user()}
					{/each}
				{:then { results }}
					{#each results as resource}
						{#await request<API.User>(resource)}
							{@render user()}
						{:then u}
							{@render user(u)}
						{:catch}
							{@render user()}
						{/await}
					{/each}
				{:catch e}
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
