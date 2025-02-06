<script lang="ts">
	import { base } from '$app/paths';
	import type * as API from '$lib/types/api';

	interface Params {
		/** The user to display (undefined or null if loading) */
		user?: API.User | null;
		/** The subtitle to display (optional) */
		subtitle?: string;
	}

	let { user, subtitle }: Params = $props();
</script>

<div class="flex size-full items-center justify-end gap-4">
	{#if !user}
		{@const loading_css = 'rounded-full bg-gray-200 motion-safe:animate-pulse dark:bg-gray-700'}

		<div class="flex size-full flex-col items-end justify-center">
			<div class="h-3 w-full {loading_css}"></div>
			{#if subtitle}
				<span>
					{subtitle}
				</span>
			{/if}
		</div>
		<div class="size-10 min-w-10 {loading_css}"></div>
	{:else}
		{@const username = user.email.split('@')[0]}
		{@const user_site = `${base}/user/${username}`}

		<div class="flex flex-col items-end justify-center">
			<a href={user_site} class="font-bold">
				{username}
			</a>
			{#if subtitle}
				<span>
					{subtitle}
				</span>
			{/if}
		</div>
		<a href={user_site}>
			<img src={user.image} alt={username} class="size-10 rounded-full object-cover" />
		</a>
	{/if}
</div>
