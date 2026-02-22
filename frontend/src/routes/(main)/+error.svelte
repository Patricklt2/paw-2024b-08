<script lang="ts">
	import { page } from '$app/state';
	import * as m from '$lib/paraglide/messages';
</script>

<div class="flex w-full flex-col items-center py-6 dark:text-gray-200">
	<div class="flex w-2/3 flex-col items-center gap-4">
		{#snippet err(txt: string, src: string)}
			<h1 class="text-4xl font-bold">{txt}</h1>
			<img {src} alt="Error" class="h-96 rounded-2xl shadow-lg dark:shadow-black/50" />
		{/snippet}

		{#if page.status === 400}
			{@render err(m.errors_400(), 'https://media.tenor.com/Q9Yo9Ib8nzoAAAAi/robot-confused.gif')}
		{:else if page.status === 401}
			{@render err(
				m.errors_401(),
				'https://cdn.dribbble.com/users/53712/screenshots/9948351/media/2397850c7727f8e70b0ec50b5a83fe76.gif'
			)}
		{:else if page.status === 403}
			{@render err(
				m.errors_403(),
				'https://cdn.dribbble.com/userupload/15815118/file/original-555c43ce059be58b864d3c917e0254d4.gif'
			)}
		{:else if page.status === 404}
			{@render err(
				m.errors_404(),
				'https://cdn.dribbble.com/users/285475/screenshots/2083086/dribbble_1.gif'
			)}
		{:else}
			{@render err(
				m.errors_500(),
				'https://cdn.dribbble.com/users/244516/screenshots/9325402/media/67b6ca9d550e1c41aafcb03e0c89467c.gif'
			)}
		{/if}

		<span class="text-sm font-extralight text-black dark:text-gray-400">
			{page.status}: {page.error?.message}
		</span>
	</div>
</div>
