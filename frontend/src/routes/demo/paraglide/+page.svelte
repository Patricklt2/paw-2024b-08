<script lang="ts">
	import * as m from '$lib/paraglide/messages.js';
	import { changeLanguage } from '$lib/modules/i18n.svelte';
</script>

<h1>{m.hello_world({ name: 'SvelteKit User' })}</h1>
<div>
	<button onclick={() => changeLanguage('es')}>es</button>
	<button onclick={() => changeLanguage('en')}>en</button>
</div>
