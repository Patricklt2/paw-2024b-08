import { goto } from '$app/navigation';
import { isActionFailure, isRedirect, type ActionFailure } from '@sveltejs/kit';
import type { EventHandler } from 'svelte/elements';

type Action = (
	form: FormData
) => Promise<Record<string, unknown> | ActionFailure<Record<string, unknown>> | void>;

export default function forms<T extends Action>(handler: T) {
	type ActionReturn = Awaited<ReturnType<T>>;
	type ActionSuccess = Exclude<ActionReturn, ActionFailure<Record<string, unknown>>>;
	type ActionFail = Extract<ActionReturn, ActionFailure<Record<string, unknown>>>;

	let form_state:
		| ((ActionSuccess extends never ? unknown : ActionSuccess) &
				(ActionFail extends never ? unknown : ActionFail['data']))
		| undefined = $state(undefined);

	return {
		onsubmit: async function (e) {
			e.preventDefault();

			const form = new FormData(e.currentTarget);
			form_state = undefined;

			try {
				const result = await handler(form);
				form_state = isActionFailure(result) ? result.data : (result as typeof form_state);
			} catch (error) {
				if (isRedirect(error)) {
					// eslint-disable-next-line svelte/no-navigation-without-resolve
					goto(error.location);
				}
			}
		} satisfies EventHandler<SubmitEvent, HTMLFormElement>,

		form: () => form_state,

		reset: () => (form_state = undefined)
	};
}
