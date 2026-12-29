document.addEventListener('keydown', event => {
    const button = event.target.closest?.('ax-accordion .accordion-button');
    if (!button || event.altKey || event.ctrlKey || event.metaKey) return;
    const buttons = Array.from(button.closest('ax-accordion').querySelectorAll('.accordion-button:not(:disabled)'));
    const index = buttons.indexOf(button);
    switch (event.key) {
        case 'ArrowDown': buttons[(index + 1) % buttons.length].focus(); break;
        case 'ArrowUp': buttons[(index + buttons.length - 1) % buttons.length].focus(); break;
        case 'Home': buttons[0].focus(); break;
        case 'End': buttons.at(-1).focus(); break;
        case 'Escape':
            if (button.getAttribute('aria-expanded') !== 'true') return;
            button.click();
            break;
        default: return;
    }
    event.preventDefault();
});
