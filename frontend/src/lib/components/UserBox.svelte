<script lang="ts">
	import { base } from '$app/paths';
	import type * as API from '$lib/types/api';

	interface Params {
		/** The user to display (undefined or null if loading) */
		user?: API.User | null;
		/** The subtitle to display (optional) */
		subtitle?: string;
		/** The position for the username and subtitle (defaults to left) */
		position?: 'left' | 'right' | 'hidden';
	}

	let { user, subtitle, position = 'left' }: Params = $props();
</script>

<div
	class="flex size-full items-center {position === 'left' ? 'justify-end' : 'justify-start'}  gap-4"
>
	{#if !user}
		{@const loading_css = 'rounded-full bg-gray-200 motion-safe:animate-pulse dark:bg-gray-700'}

		{#if position === 'left'}
			{@render title(undefined, loading_css, subtitle)}
		{/if}
		<div class="size-10 min-w-10 {loading_css}"></div>
		{#if position === 'right'}
			{@render title(undefined, loading_css, subtitle)}
		{/if}
	{:else}
		{@const username = user.email.split('@')[0]}
		{@const href = `${base}/user/${username}`}

		{#if position === 'left'}
			{@render title(username, href, subtitle)}
		{/if}
		<a {href} class="grid size-10 grid-cols-1 grid-rows-1">
			<img
				src={user.image}
				alt={username}
				class="col-start-1 row-start-1 size-full rounded-full object-cover"
			/>

			{#snippet laurel(rank: 'gold' | 'silver' | 'bronze')}
				<img
					src="{base}/cached/laurels/{rank}.png"
					alt="{rank} user"
					class="z-10 col-start-1 row-start-1 size-12 overflow-visible object-cover"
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
			<a href={href_or_css} class="font-bold">
				{username}
			</a>
			{#if subtitle}
				<span>
					{subtitle}
				</span>
			{/if}
		</div>
	{:else}
		<div
			class="flex size-full flex-col {position === 'left'
				? 'items-end'
				: 'items-start'} justify-center"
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
