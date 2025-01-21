// Acá puede ir la revalidación del JWT cada vez que el usuario abre la web
import type { ServerInit } from '@sveltejs/kit';

export const init: ServerInit = async () => {
	if (localStorage.getItem('jwt') === null) {
		return;
	}

	// Revalidar el JWT
	try {
		const response = await fetch('/api/v1/users/renovate', {
			method: 'POST',
			headers: {
				Authorization: `Bearer ${localStorage.getItem('jwt')}`
			}
		});

		if (response.status !== 200) {
			throw response;
		}

		localStorage.setItem('jwt', await response.text());
	} catch (error) {
		console.error('Error al revalidar el JWT:', error);
	}
};
