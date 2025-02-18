<script lang="ts">
	import { page } from '$app/state';
	import * as m from '$lib/paraglide/messages';
</script>

<div class="flex w-full flex-col items-center py-6">
	<div class="flex w-2/3 flex-col items-center gap-4">
		{#snippet image(src: string)}
			<img {src} alt="Error" class="h-96" />
		{/snippet}

		{#if page.status === 400}
			<h1>
				{m.errors_400()}
			</h1>
			{@render image('https://media.tenor.com/Q9Yo9Ib8nzoAAAAi/robot-confused.gif')}
		{:else if page.status === 401}
			<h1>
				{m.errors_401()}
			</h1>
			{@render image(
				'https://cdn.dribbble.com/users/53712/screenshots/9948351/media/2397850c7727f8e70b0ec50b5a83fe76.gif'
			)}
		{:else if page.status === 403}
			<h1>
				{m.errors_403()}
			</h1>
			{@render image(
				'https://cdn.dribbble.com/userupload/15815118/file/original-555c43ce059be58b864d3c917e0254d4.gif'
			)}
		{:else if page.status === 404}
			<h1>
				{m.errors_404()}
			</h1>
			{@render image('https://cdn.dribbble.com/users/285475/screenshots/2083086/dribbble_1.gif')}
		{:else}
			<h1>
				{m.errors_500()}
			</h1>
			{@render image(
				'https://cdn.dribbble.com/users/244516/screenshots/9325402/media/67b6ca9d550e1c41aafcb03e0c89467c.gif'
			)}
		{/if}

		<span class="text-sm font-extralight text-transparent hover:text-black">
			{page.status}: {page.error?.message}
		</span>
	</div>
</div>

<style lang="postcss">
	@reference "tailwindcss/theme";
	h1 {
		@apply text-4xl font-bold;
	}
</style>
