<script lang="ts">
	import * as m from '$lib/paraglide/messages.js';
	import { resolve } from '$app/paths';
	import { currentLanguage } from '$lib/modules/i18n.svelte';
	import { form, onsubmit } from './form.svelte';
	import { version } from '$app/environment';

	let pswd = $state('');
	let pswd2 = $state('');
	let repeat_input: HTMLInputElement | null = $state(null);

	$effect(() => {
		repeat_input?.setCustomValidity(pswd !== pswd2 ? m.signup_error_password() : '');
	});
</script>

<form
	class="flex h-screen w-screen items-center justify-center bg-neutral-100 dark:bg-slate-900 dark:text-gray-200"
	enctype="multipart/form-data"
	{onsubmit}
>
	<div class="flex w-1/4 flex-col items-center gap-2.5">
		<a href={resolve('/')}>
			<img src={resolve(`/cached/logos/blue.png?v=${version}`)} alt="ITBA Exchange" />
		</a>
		<h2 class="text-3xl font-bold">
			{m.login_title()}
		</h2>
		<div class="my-6 flex w-full flex-col items-center gap-8">
			<label
				for="email"
				class="flex w-full flex-col gap-2 text-xl font-bold text-neutral-800 dark:text-gray-300"
			>
				{m.login_email()} (@itba.edu.ar):
				<input
					type="email"
					pattern=".+@itba\.edu\.ar"
					id="email"
					name="email"
					maxlength="256"
					value={form()?.email ?? ''}
					placeholder=" "
					class="w-full rounded-md border-b border-neutral-600 p-2 text-base font-normal outline-0
						not-placeholder-shown:valid:border-sky-800 not-placeholder-shown:invalid:border-red-700 focus:border-sky-800
						dark:border-slate-600 dark:bg-slate-800 dark:text-white dark:focus:border-sky-400"
					required
				/>
			</label>
			<label
				for="pswd"
				class="flex w-full flex-col gap-2 text-xl font-bold text-neutral-800 dark:text-gray-300"
			>
				{m.login_password()}:
				<input
					type="password"
					id="pswd"
					name="password"
					minlength="8"
					maxlength="256"
					bind:value={pswd}
					placeholder=" "
					class="w-full rounded-md border-b border-neutral-600 p-2 text-base font-normal outline-0
						not-placeholder-shown:valid:border-sky-800 not-placeholder-shown:invalid:border-red-700 focus:border-sky-800 dark:border-slate-600
						dark:bg-slate-800 dark:text-white dark:focus:border-sky-400"
					required
				/>
			</label>
			<label
				for="pswd2"
				class="flex w-full flex-col gap-2 text-xl font-bold text-neutral-800 dark:text-gray-300"
			>
				{m.signup_repeat_password()}:
				<input
					type="password"
					id="pswd2"
					name="password"
					minlength="8"
					maxlength="256"
					bind:value={pswd2}
					bind:this={repeat_input}
					placeholder=" "
					class="w-full rounded-md border-b border-neutral-600 p-2 text-base font-normal outline-0
						not-placeholder-shown:not-invalid:border-sky-800 not-placeholder-shown:invalid:border-red-700 focus:border-sky-800 dark:border-slate-600
						dark:bg-slate-800 dark:text-white dark:focus:border-sky-400"
					required
				/>
			</label>
		</div>
		<input type="hidden" name="language" value={currentLanguage()} />
		{#if form()?.error}
			{@const { error } = form() as Exclude<ReturnType<typeof form>, undefined>}
			<p class="text-red-700 dark:text-red-400">
				{#if error.status === 400}
					{m.login_error()}
				{:else if error.status === 409}
					{m.signup_error_duplicate()}
				{:else}
					{error.message}
				{/if}
			</p>
		{/if}
		<button
			type="submit"
			class="w-full cursor-pointer rounded-full bg-sky-800 py-2 text-xl font-bold text-white transition-colors hover:bg-sky-700 dark:bg-sky-700 dark:hover:bg-sky-600"
		>
			{m.signup_button()}
		</button>
		<a
			href={resolve('/login')}
			class="text-blue-900 underline decoration-blue-900 dark:text-sky-400 dark:decoration-sky-400"
		>
			{m.signup_incentive()}
		</a>
	</div>
</form>
