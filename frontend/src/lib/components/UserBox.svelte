<script lang="ts">
	import { resolve } from '$app/paths';
	import { version } from '$app/environment';

	import type * as API from '$lib/types/api';

	interface Params {
		/** The user to display (undefined or null if loading) */
		user?: API.User | null;
		/** The subtitle to display (optional) */
		subtitle?: string;
		/** The position for the username and subtitle (defaults to left) */
		position?: 'left' | 'right' | 'hidden';
		/** The community to display the user in (optional). */
		community?: API.Community;
		/** The profile picture resolution scale */
		full?: boolean;
	}

	let { user, subtitle, position = 'left', community, full = false }: Params = $props();
</script>

<div
	class="flex size-full items-center {position === 'left'
		? 'justify-end'
		: 'justify-start'} gap-4 dark:text-gray-200"
	data-testid="user-skeleton"
>
	{#if !user}
		{@const loading_css = 'rounded-full bg-gray-200 motion-safe:animate-pulse dark:bg-gray-700'}

		{#if position === 'left'}
			{@render title(undefined, loading_css, subtitle)}
		{/if}
		<div class="{position === 'hidden' ? 'size-full' : 'size-10'} min-w-10 {loading_css}"></div>
		{#if position === 'right'}
			{@render title(undefined, loading_css, subtitle)}
		{/if}
	{:else}
		{@const username = user.username}
		{@const href = position !== 'hidden' ? resolve('/(main)/user/[username]', user) : '#'}

		{#if position === 'left'}
			{@render title(username, href, subtitle)}
		{/if}
		<a
			{href}
			class="grid grid-cols-1 grid-rows-1 {position === 'hidden'
				? 'size-full cursor-default'
				: 'size-10'}"
		>
			<div class="col-start-1 row-start-1 flex size-full justify-center">
				{#if user.links.image}
					<img
						src={full ? user.links.image : user.links.pfp}
						alt={username}
						class="size-5/6 rounded-full object-cover"
					/>
				{:else}
					{@const colors = {
						A: '#AA47BD',
						B: '#7D57C1',
						C: '#7B1FA4',
						D: '#79929E',
						E: '#455A65',
						F: '#EC417A',
						G: '#C1175C',
						H: '#5D6AC0',
						I: '#0388D2',
						J: '#0098A9',
						K: '#00897B',
						L: '#004D40',
						M: '#68A039',
						N: '#34691E',
						O: '#8C6E63',
						P: '#5D4138',
						Q: '#EF6C00',
						R: '#F6511E',
						S: '#BD360B',
						T: '#5D6AC0',
						U: '#0388D2',
						V: '#0098A9',
						W: '#AA47BD',
						X: '#7D57C1',
						Y: '#7B1FA4',
						Z: '#79929E'
					}}
					{@const initial = username.at(0)!.toUpperCase() as keyof typeof colors}

					<span
						style:background-color={colors[initial] ?? colors['A']}
						class="flex size-5/6 items-center justify-center rounded-full font-bold text-white"
						class:text-7xl={full}
					>
						{initial}
					</span>
				{/if}
			</div>

			{#snippet laurel(rank: 'gold' | 'silver' | 'bronze')}
				<img
					src={resolve(`/cached/laurels/${rank}.png?v=${version}`)}
					alt="{rank} user"
					class="z-10 col-start-1 row-start-1 size-[110%] overflow-visible object-cover"
				/>
			{/snippet}

			{#if user.rank === 1}
				{@render laurel('gold')}
			{:else if user.rank === 2}
				{@render laurel('silver')}
			{:else if user.rank === 3}
				{@render laurel('bronze')}
			{/if}
		</a>
		{#if position === 'right'}
			{@render title(username, href, subtitle)}
		{/if}
	{/if}
</div>

<!-- I'm so sorry -->
{#snippet title(username?: string, href_or_css?: string, subtitle?: string)}
	{#if username}
		<div class="flex flex-col {position === 'left' ? 'items-end' : 'items-start'} justify-center">
			<div class="flex items-center gap-0.5">
				<!-- eslint-disable-next-line svelte/no-navigation-without-resolve -->
				<a href={href_or_css} class="font-bold">
					{username}
				</a>
				{#if user?.admin}
					<svg
						xmlns="http://www.w3.org/2000/svg"
						viewBox="0 0 24 24"
						fill="currentColor"
						class="size-4 text-amber-500"
					>
						<path
							fill-rule="evenodd"
							d="M12.516 2.17a.75.75 0 0 0-1.032 0 11.209 11.209 0 0 1-7.877 3.08.75.75 0 0 0-.722.515A12.74 12.74 0 0 0 2.25 9.75c0 5.942 4.064 10.933 9.568 12.318a.75.75 0 0 0 .364 0c5.504-1.385 9.568-6.376 9.568-12.318 0-1.35-.26-2.65-.735-3.86a.75.75 0 0 0-.722-.515 11.209 11.209 0 0 1-7.877-3.08ZM7.28 9.04a.75.75 0 0 0-1.06 1.06l3 3a.75.75 0 0 0 1.06 0l5.5-5.5a.75.75 0 0 0-1.06-1.06l-4.97 4.97-2.47-2.47Z"
							clip-rule="evenodd"
						/>
					</svg>
				{/if}

				{#if user?.blocked}
					<svg
						xmlns="http://www.w3.org/2000/svg"
						viewBox="0 0 24 24"
						fill="currentColor"
						class="size-4 text-red-500"
					>
						<path
							fill-rule="evenodd"
							d="M12 1.5a5.25 5.25 0 0 0-5.25 5.25v3a3 3 0 0 0-3 3v6.75a3 3 0 0 0 3 3h10.5a3 3 0 0 0 3-3v-6.75a3 3 0 0 0-3-3v-3c0-2.9-2.35-5.25-5.25-5.25Zm3.75 8.25v-3a3.75 3.75 0 1 0-7.5 0v3h7.5Z"
							clip-rule="evenodd"
						/>
					</svg>
				{/if}
				{#if community}
					<a
						href={resolve('/(main)/community/[name]', community)}
						class="text-sm text-blue-600 underline dark:text-blue-400"
					>
						@{community.name}
					</a>
				{/if}
			</div>
			{#if subtitle}
				<span class="text-sm text-slate-600 dark:text-slate-400">
					{subtitle}
				</span>
			{/if}
		</div>
	{:else}
		<div
			class="flex size-full w-24 flex-col items-end justify-center text-neutral-400 dark:text-neutral-500"
		>
			<div class="h-3 w-full {href_or_css}"></div>
			{#if subtitle}
				<span>
					{subtitle}
				</span>
			{/if}
		</div>
	{/if}
{/snippet}
