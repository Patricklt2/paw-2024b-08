<script lang="ts">
	import * as m from '$lib/paraglide/messages.js';
	import UserBox from '$lib/components/UserBox.svelte';
	import type { PageData } from './$types';
	import { base } from '$app/paths';

	let { data }: { data: PageData } = $props();

	const user = $derived(data.user);
	const username = $derived(user.email.split('@')[0]);
</script>

<div class="profile grid size-full gap-4 p-6">
	<h1 class="text-3xl font-bold">{m.profile_title()}</h1>
	<div class="flex justify-center">
		<div
			class="profile-content md-shadow grid h-fit w-2/3 max-w-4xl gap-x-8 gap-y-6 rounded-3xl bg-sky-800 p-8"
		>
			<div class="row-span-2 flex flex-col items-center">
				<div class="size-56 rounded-full">
					<UserBox position="hidden" {user} />
				</div>
				<h1 class="text-3xl font-bold text-white">{username}</h1>
			</div>
			<div class="flex size-full flex-col justify-center gap-2 rounded-3xl bg-white px-4">
				<h1 class="text-2xl font-bold">{m.profile_info()}</h1>
				<hr class="h-px border-0 bg-sky-300" />
				<div class="flex">
					<h1 class="text-2xl font-bold">{m.profile_email()}:&nbsp;</h1>
					<p class="text-2xl">{user.email}</p>
				</div>
				<div class="flex">
					<h1 class="text-2xl font-bold">{m.profile_lang()}:&nbsp;</h1>
					<p class="text-2xl">{m.languages({ lang: user.language.toLowerCase() })}</p>
				</div>
			</div>
			<div
				class="col-start-2 flex size-full flex-col justify-center gap-2 rounded-3xl bg-white px-4"
			>
				<h1 class="text-2xl font-bold">{m.profile_content()}</h1>
				<div class="flex gap-2 text-center">
					<a
						href="{base}/user/{username}/threads"
						class="h-fit w-full cursor-pointer rounded-full bg-blue-950 py-2 text-xl font-bold text-white transition-colors hover:bg-sky-300 hover:text-blue-950"
					>
						{m.profile_threads()}
					</a>
					<a
						href="{base}/user/{username}/articles"
						class="h-fit w-full cursor-pointer rounded-full bg-blue-950 py-2 text-xl font-bold text-white transition-colors hover:bg-sky-300 hover:text-blue-950"
					>
						{m.profile_articles()}
					</a>
				</div>
			</div>
		</div>
	</div>
</div>

<style>
	.profile {
		grid-template-rows: auto 1fr;
		grid-template-columns: auto;
	}

	.profile-content {
		grid-template-rows: auto auto;
		grid-template-columns: auto 1fr;
	}
</style>
