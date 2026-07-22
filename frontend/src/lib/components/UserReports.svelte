<script lang="ts">
	import { resolve } from '$app/paths';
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

	let userData = $derived(
		request<API.User>(report ? { type: 'user', link: report.links.user } : null)
	);
	let resourceData = $derived(
		request<API.Thread | API.Answer | API.Article>(
			report
				? {
						type: report?.type.slice(0, -1) as 'thread' | 'answer' | 'article',
						link: report.links.resource
					}
				: null
		)
	);

	let actionTaken = $state<'accepted' | 'blocked' | 'rejected' | null>(null);

	async function handleAccept(report: API.Report) {
		const status = new FormData();
		status.set('status', 'approved');

		try {
			await Promise.all([patch(report.links.self, status), del(report.links.resource)]);
			actionTaken = 'accepted';
		} catch (e) {
			if (e instanceof ApiError) {
				return fail(e.status, { status: e.status });
			}

			return fail(500, { status: 500 });
		}
	}

	async function handleAcceptAndBlock(report: API.Report) {
		const status = new FormData();
		status.set('status', 'approved');

		const role = new FormData();
		role.append('blocked', 'true');

		try {
			await Promise.all([
				patch(report.links.self, status),
				del(report.links.resource),
				patch((await resourceData).links.user, role)
			]);
			actionTaken = 'blocked';
		} catch (e) {
			if (e instanceof ApiError) {
				return fail(e.status, { status: e.status });
			}

			return fail(500, { status: 500 });
		}
	}

	async function handleReject(report: API.Report) {
		const status = new FormData();
		status.set('status', 'rejected');

		try {
			await patch(report.links.self, status);
			actionTaken = 'rejected';
		} catch (e) {
			if (e instanceof ApiError) {
				return fail(e.status, { status: e.status });
			}

			return fail(500, { status: 500 });
		}
	}
</script>

<div class="justify-top flex size-full flex-col gap-y-2 pl-4 dark:text-gray-200">
	{#if !report}
		<h1 data-testid="loading-test">{m.loading()}</h1>
	{:else}
		{#await Promise.all([userData, resourceData])}
			<h1>{m.loading()}</h1>
		{:then [userData, resourceData]}
			<hr class="h-0.5 w-[90%] border-0 bg-gray-300 dark:bg-gray-700" />
			<div class=":*text-md flex gap-x-1">
				{#if report.type === 'threads'}
					<a
						href={resolve('/(main)/thread/[id]', { id: resourceData.id.toString() })}
						class="cursor-pointer font-bold text-blue-700 dark:text-blue-400"
					>
						{m.reports_report_title()}:
					</a>
					<h1>{(resourceData as API.Thread)?.title}</h1>
				{:else if report.type === 'answers'}
					<a
						href={resolve('/(main)/answer/[id]', { id: resourceData.id.toString() })}
						class="cursor-pointer font-bold text-blue-700 dark:text-blue-400"
					>
						{m.reports_report_answer()}:
					</a>
					<h1>{(resourceData as API.Answer)?.body}</h1>
				{:else if report.type === 'articles'}
					<a
						href={resolve('/(main)/article/[id]', { id: resourceData.id.toString() })}
						class="cursor-pointer font-bold text-blue-700 dark:text-blue-400"
					>
						{m.reports_report_title()}:
					</a>
					<h1>{(resourceData as API.Article)?.title}</h1>
				{/if}
			</div>
			<div class=":*text-md flex gap-x-1">
				<a
					href={resolve('/(main)/user/[username]', userData)}
					class="cursor-pointer font-bold text-blue-700 dark:text-blue-400"
				>
					{m.reports_report_user()}:
				</a>
				<h1>{(userData as API.User)?.username}</h1>
			</div>

			<div class=":*text-md flex gap-x-1">
				<h1 class="font-bold text-blue-700 dark:text-blue-400">{m.reports_report_reason()}:</h1>
				<h1>{report.body}</h1>
			</div>
			{#if !actionTaken}
				<div
					class="button-grid grid h-fit w-fit gap-x-3 *:h-fit *:w-fit *:cursor-pointer *:rounded-md *:px-12 *:py-0.5 *:text-sm *:text-white *:transition-colors"
				>
					<button
						onclick={() => handleAccept(report)}
						class="bg-emerald-600 text-white hover:bg-emerald-700 dark:bg-emerald-500/20 dark:text-emerald-400 dark:hover:bg-emerald-500/50 dark:hover:text-white"
						data-testid="test-accept">{m.reports_accept_button()}</button
					>
					<button
						onclick={() => handleAcceptAndBlock(report)}
						class="bg-amber-500 text-white hover:bg-amber-600 dark:bg-amber-500/20 dark:text-amber-400 dark:hover:bg-amber-500/50 dark:hover:text-white"
						data-testid="test-block&accept">{m.reports_accept_block_button()}</button
					>
					<button
						onclick={() => handleReject(report)}
						class="bg-red-600 text-white hover:bg-red-700 dark:bg-rose-500/20 dark:text-rose-400 dark:hover:bg-rose-500/50 dark:hover:text-white"
						data-testid="reject-test">{m.reports_reject_button()}</button
					>
				</div>
			{:else}
				<div class=":*text-md flex gap-x-1">
					<h1 class="font-bold text-blue-700 dark:text-blue-400">{m.report_status()}</h1>
					<h1>
						{#if actionTaken === 'accepted'}
							{m.report_accept_status()}
						{:else if actionTaken === 'blocked'}
							{m.report_block_status()}
						{:else if actionTaken === 'rejected'}
							{m.report_reject_status()}
						{/if}
					</h1>
				</div>
			{/if}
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
