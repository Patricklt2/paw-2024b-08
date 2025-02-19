<script lang="ts">
	import { base } from '$app/paths';
	import { ApiError, request } from '$lib/modules/api.svelte';
	import * as API from '$lib/types/api';
	import Toast from './Toast.svelte';

	interface Params {
		/** The user to display (undefined or null if loading) */
		report?: API.Report | null;
	}

	let { report }: Params = $props();

	let userData = $derived(request<API.User>(report?.user ?? null));
	let resourceData = $derived(
		request<API.Thread | API.Answer | API.Article>(report?.resource ?? null)
	);
</script>

<div class="flex size-full flex-col justify-center gap-y-2 pl-4">
	{#if !report}
		<h1>pain</h1>
	{:else}
		{#await Promise.all([userData, resourceData])}
			<h1>Loading...</h1>
		{:then [userData, resourceData]}
			<hr class="h-0.5 w-[90%] border-0 bg-gray-300" />
			<div class=":*text-md flex gap-x-1">
				{#if report.type === 'threads'}
					<a
						href="{base}/thread/{(resourceData as API.Thread)?.id}"
						class="cursor-pointer font-bold text-blue-700">Titulo:</a
					>
					<h1>{(resourceData as API.Thread)?.title}</h1>
				{:else if report.type === 'answers'}
					<a
						href="{base}/answer/{(resourceData as API.Answer)?.id}"
						class="cursor-pointer font-bold text-blue-700">Respuesta:</a
					>
					<h1>{(resourceData as API.Answer)?.body}</h1>
				{:else if report.type === 'articles'}
					<a
						href="{base}/article/{(resourceData as API.Article)?.id}"
						class="cursor-pointer font-bold text-blue-700">Titulo:</a
					>
					<h1>{(resourceData as API.Article)?.title}</h1>
				{/if}
			</div>
			<div class=":*text-md flex gap-x-1">
				<a
					href="{base}/user/{(userData as API.User)?.email?.split('@')[0]}"
					class="cursor-pointer font-bold text-blue-700">Usuario:</a
				>
				<h1>{(userData as API.User)?.email?.split('@')[0]}</h1>
			</div>

			<div class=":*text-md flex gap-x-1">
				<h1 class="font-bold text-blue-700">Razon:</h1>
				<h1>{report.body}</h1>
			</div>
			<div
				class="button-grid *:text-md grid h-fit w-fit gap-x-3 *:h-fit *:cursor-pointer *:rounded-md *:px-12 *:py-0.5 *:text-white *:transition-colors"
			>
				<button class="bg-green-600 hover:bg-green-700">Aceptar</button>
				<button class="bg-red-700 hover:bg-red-800">Rechazar</button>
				<button class="bg-yellow-600 hover:bg-yellow-700">Ignorar</button>
			</div>
		{:catch error}
			<Toast message={error.message} --bg-color="red" --color="black" />
		{/await}
	{/if}
</div>

<style>
	.button-grid {
		grid-template-rows: auto;
		grid-template-columns: 33% 33% 33%;
	}
</style>
