let curr = null;
let dictionary = [];

function closest(query) {
    const normalized = query.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase();

    return dictionary.find(e => {
        if (e.checked()) return false;
        return e.index.startsWith(normalized);
    }) ?? null;
}

const tags = document.querySelectorAll('.tag span');

// https://codepen.io/dwidomski/pen/OWOBdr but with some tweaks :)
dictionary = [...tags].map(tag => ({
    el: tag,
    name: tag.innerText.trim(),
    index: tag.innerText.trim().normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase(),
    checked: () => tag.classList.contains('clicked')
})).sort((a, b) => a.name.localeCompare(b.name));

const sayt = document.querySelector('.js-sayt');
const suggestionOutput = document.querySelector('.js-sayt-suggestion');

function displaySuggestion(inputValue, suggestionText) {
    if (!suggestionText) {
        suggestionOutput.innerText = "";
        return;
    }

    const remainingSuggestion = suggestionText.substring(inputValue.length);

    suggestionOutput.innerText = inputValue + remainingSuggestion;
}

sayt.addEventListener('keydown', event => {
    if (event.key === 'Tab' && curr) {
        event.preventDefault();

        event.target.value = curr.name;
        displaySuggestion("");
    }

    if (event.key === 'Enter') {
        event.preventDefault();

        if (curr) {
            curr.el.click();
            curr = null;

            event.target.value = "";
            displaySuggestion("");
        }
    }
});

sayt.addEventListener('input', event => {
    const input = event.target;
    const value = input.value;

    curr = value.length ? closest(value) : null;
    displaySuggestion(value, curr?.name);
});
