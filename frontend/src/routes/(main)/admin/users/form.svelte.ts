import { goto } from '$app/navigation';
import { page } from '$app/state'; 
import forms from '$lib/modules/forms.svelte';

async function handler(form: FormData) {
    const name = form.get('name')?.toString() ?? '';
    
    const url = new URL(page.url);
    
    if (name) {
        url.searchParams.set('name', name);
    } else {
        url.searchParams.delete('name');
    }

    await goto(url, { keepFocus: true, noScroll: true });

    return { name };
}

export const { form, onsubmit } = forms<typeof handler>(handler);