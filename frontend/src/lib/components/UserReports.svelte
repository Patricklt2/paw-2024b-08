<script lang="ts">
	import { base } from '$app/paths';
	import { ApiError, del, patch, request } from '$lib/modules/api.svelte';
	import * as API from '$lib/types/api';
	import { fail } from '@sveltejs/kit';
	import Toast from './Toast.svelte';
	import * as m from '$lib/paraglide/messages.js';

	interface Params {
		/** The user to display (undefined or null if loading) */
		report?: API.Report | null;
	}

	let { report }: Params = $props();

	let userData = $derived(request<API.User>(report?.links.user ?? null, { type: 'user' }));
	let resourceData = $derived(
		request<API.Thread | API.Answer | API.Article>(report?.links.resource ?? null, {
			type: report?.type.slice(0, -1) as 'thread' | 'answer' | 'article'
		})
	);

	async function handleAccept(report: API.Report) {
		const status = new FormData();
		status.append('status', 'approved');

		try {
			await Promise.all([
				patch(`/api/reports/${report.type}/${report.id}`, status),
				del(`/api/${report.type}/${(await resourceData).id}`)
			]);

			return {};
		} catch (e) {
			if (e instanceof ApiError) {
				return fail(e.status, { status: e.status });
			}
			return fail(500, { status: 500 });
		}
	}

	async function handleAcceptAndBlock(report: API.Report) {
		const status = new FormData();
		status.append('status', 'approved');

		const role = new FormData();
		role.append('role', 'block');

		try {
			await Promise.all([
				patch(`/api/reports/${report.type}/${report.id}`, status),
				del(`/api/${report.type}/${(await resourceData).id}`),
				patch((await resourceData).links.user, role)
			]);

			return {};
		} catch (e) {
			if (e instanceof ApiError) {
				return fail(e.status, { status: e.status });
			}
			return fail(500, { status: 500 });
		}
	}

	async function handleReject(report: API.Report) {
		const status = new FormData();
		status.append('status', 'rejected');

		try {
			await patch(`/api/reports/${report.type}/${report.id}`, status);
			return {};
		} catch (e) {
			if (e instanceof ApiError) {
				return fail(e.status, { status: e.status });
			}
			return fail(500, { status: 500 });
		}
	}
</script>

<div class="justify-top flex size-full flex-col gap-y-2 pl-4">
	{#if !report}
		<h1 data-testid="loading-test">{m.loading()}</h1>
	{:else}
		{#await Promise.all([userData, resourceData])}
			<h1>{m.loading()}</h1>
		{:then [userData, resourceData]}
			<hr class="h-0.5 w-[90%] border-0 bg-gray-300" />
			<div class=":*text-md flex gap-x-1">
				{#if report.type === 'threads'}
					<a
						href="{base}/thread/{(resourceData as API.Thread)?.id}"
						class="cursor-pointer font-bold text-blue-700">{m.reports_report_title()}:</a
					>
					<h1>{(resourceData as API.Thread)?.title}</h1>
				{:else if report.type === 'answers'}
					<a
						href="{base}/answer/{(resourceData as API.Answer)?.id}"
						class="cursor-pointer font-bold text-blue-700">{m.reports_report_answer()}:</a
					>
					<h1>{(resourceData as API.Answer)?.body}</h1>
				{:else if report.type === 'articles'}
					<a
						href="{base}/article/{(resourceData as API.Article)?.id}"
						class="cursor-pointer font-bold text-blue-700">{m.reports_report_title()}:</a
					>
					<h1>{(resourceData as API.Article)?.title}</h1>
				{/if}
			</div>
			<div class=":*text-md flex gap-x-1">
				<a
					href="{base}/user/{(userData as API.User)?.email?.split('@')[0]}"
					class="cursor-pointer font-bold text-blue-700">{m.reports_report_user()}:</a
				>
				<h1>{(userData as API.User)?.email?.split('@')[0]}</h1>
			</div>

			<div class=":*text-md flex gap-x-1">
				<h1 class="font-bold text-blue-700">{m.reports_report_reason()}:</h1>
				<h1>{report.body}</h1>
			</div>
			<div
				class="button-grid grid h-fit w-fit gap-x-3 *:h-fit *:w-fit *:cursor-pointer *:rounded-md *:px-12 *:py-0.5 *:text-sm *:text-white *:transition-colors"
			>
				<button
					onclick={() => handleAccept(report)}
					class="bg-green-600 hover:bg-green-700"
					data-testid="test-accept">{m.reports_accept_button()}</button
				>
				<button
					onclick={() => handleAcceptAndBlock(report)}
					class="bg-yellow-600 hover:bg-yellow-700"
					data-testid="test-block&accept">{m.reports_accept_block_button()}</button
				>
				<button
					onclick={() => handleReject(report)}
					class="bg-red-700 hover:bg-red-800"
					data-testid="reject-test">{m.reports_reject_button()}</button
				>
			</div>
		{:catch error}
			<Toast message={error.message} --bg-color="red" --color="black" />
		{/await}
	{/if}
</div>

<style>
	.button-grid {
		grid-template-rows: auto;
		grid-template-columns: auto auto auto;
	}
</style>
