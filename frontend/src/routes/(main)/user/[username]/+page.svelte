<script lang="ts">
	import type { PageData } from './$types';
	import type { Languages } from '$lib/types/api';

	import UserBox from '$lib/components/UserBox.svelte';
	import Toast from '$lib/components/Toast.svelte';

	import { logout, patch, upload } from '$lib/modules/api.svelte';
	import { changeLanguage } from '$lib/modules/i18n.svelte';
	import { base } from '$app/paths';
	import { goto } from '$app/navigation';

	import * as m from '$lib/paraglide/messages.js';

	let { data }: { data: PageData } = $props();

	const user = $derived(data.user);
	const owner = $derived(data.owner);

	let success = $state(null as boolean | null);

	async function change_pfp(html: HTMLFormElement) {
		success = null;
		if (!html) return;

		const form = new FormData(html);

		let image: string | null;
		try {
			image = await upload(form.get('image') as File);
			if (!image) throw new Error('Upload failed');
		} catch (e) {
			console.error(e);
			success = false;
			return;
		}

		const body = new FormData();
		body.append('image', image);

		try {
			await patch(user.links.self, body);
			success = true;
		} catch (e) {
			console.error(e);
			success = false;
		}
	}

	async function change_language(html: HTMLFormElement) {
		success = null;
		if (!html) return;

		const form = new FormData(html);

		const pre = user.language;
		const lang = form.get('language') as Languages;

		try {
			user.language = lang;
			await patch(user.links.self, form);

			success = true;
			changeLanguage(lang);
		} catch (e) {
			console.error(e);

			user.language = pre;
			success = false;
		}
	}

	async function bye() {
		await logout();
		await goto(base);
	}
</script>

<div class="profile grid size-full gap-4 p-6 dark:text-gray-200">
	{#if owner}
		<h1 class="text-3xl font-bold">{m.profile_title()}</h1>
	{:else}
		<h1 class="text-3xl font-bold">{m.profile_title_alt()}{user.username}</h1>
	{/if}
	<div class="flex justify-center">
		<div
			class="profile-content md-shadow grid h-fit w-2/3 max-w-4xl gap-x-8 gap-y-6 rounded-3xl bg-sky-800 p-8 dark:bg-sky-900 dark:shadow-black/30"
		>
			<div class="row-span-2 flex flex-col items-center">
				<div class="size-56 rounded-full">
					{#if owner}
						<form onchange={(e) => change_pfp(e.currentTarget)} class="group relative h-full">
							<div class="size-full transition-discrete duration-500 group-hover:blur-xs">
								<UserBox position="hidden" {user} full />
							</div>
							<label
								for="image"
								class="absolute top-0 left-0 z-20 flex size-full cursor-pointer
									flex-col items-center justify-center text-white
									opacity-0 transition-opacity duration-500 group-hover:opacity-100"
							>
								<svg
									xmlns="http://www.w3.org/2000/svg"
									viewBox="0 0 24 24"
									fill="currentColor"
									class="size-6"
								>
									<path
										d="M21.731 2.269a2.625 2.625 0 0 0-3.712 0l-1.157 1.157 3.712 3.712 1.157-1.157a2.625 2.625 0 0 0 0-3.712ZM19.513 8.199l-3.712-3.712-12.15 12.15a5.25 5.25 0 0 0-1.32 2.214l-.8 2.685a.75.75 0 0 0 .933.933l2.685-.8a5.25 5.25 0 0 0 2.214-1.32L19.513 8.2Z"
									/>
								</svg>
								{m.profile_edit()}
							</label>
							<input
								type="file"
								name="image"
								id="image"
								accept="image/jpeg,image/png,image/gif"
								class="size-0"
							/>
						</form>
					{:else}
						<UserBox position="hidden" {user} full />
					{/if}
				</div>
				<h1 class="text-3xl font-bold text-white">{user.username}</h1>
			</div>
			<div class="flex size-full flex-col justify-center gap-2 rounded-3xl bg-white px-4 dark:bg-slate-800">
				<h1 class="text-2xl font-bold">{m.profile_info()}</h1>
				<hr class="h-px border-0 bg-sky-300 dark:bg-sky-700" />
				<div class="flex">
					<h1 class="text-2xl font-bold">{m.profile_email()}:&nbsp;</h1>
					<p class="text-2xl dark:text-gray-300">{user.username}@itba.edu.ar</p>
				</div>
				<div class="flex gap-1">
					<h1 class="text-2xl font-bold">{m.profile_lang()}:</h1>
					{#if owner}
						<form onchange={(e) => change_language(e.currentTarget)} class="flex gap-2">
							<select name="language" class="border px-4 text-lg font-bold
							dark:border-slate-600 dark:bg-slate-700 dark:text-gray-200" value={user.language}>
								<option value="en">{m.select_english()}</option>
								<option value="es">{m.select_spanish()}</option>
							</select>
						</form>
					{:else}
						<p class="text-2xl dark:text-gray-300">
							{m.languages({ lang: user.language.toLowerCase() as Languages })}
						</p>
					{/if}
				</div>
			</div>
			<div
				class="col-start-2 flex size-full flex-col justify-center gap-2 rounded-3xl bg-white px-4 dark:bg-slate-800"
			>
				<h1 class="text-2xl font-bold">{m.profile_content()}</h1>
				<div class="flex gap-2 text-center">
					<a
						href="{base}/user/{user.username}/threads"
						class="h-fit w-full cursor-pointer rounded-full bg-blue-950 py-2 text-xl font-bold text-white transition-colors hover:bg-sky-300 hover:text-blue-950
						dark:bg-slate-700 dark:hover:bg-sky-600 dark:hover:text-white"
					>
						{m.profile_threads()}
					</a>
					{#if owner}
						<button
							onclick={bye}
							class="h-fit w-full cursor-pointer rounded-full bg-blue-950 py-2 text-xl font-bold text-white transition-colors hover:bg-sky-300 hover:text-blue-950
							dark:bg-slate-700 dark:hover:bg-red-600 dark:hover:text-white"
						>
							{m.profile_logout()}
						</button>
					{/if}
				</div>
			</div>
		</div>
	</div>
</div>

{#if success}
	<Toast message={m.success()} --bg-color="green" --color="white" />
{:else if success === false}
	<Toast message={m.error()} --bg-color="#00598a" --color="white" />
{/if}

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
