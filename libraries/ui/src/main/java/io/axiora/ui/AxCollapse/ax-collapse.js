document.addEventListener('keydown', event => {
    if (event.key !== 'Escape' || event.defaultPrevented) return;
    const host = event.target.closest?.('ax-collapse');
    const button = host?.querySelector(':scope > .trigger[aria-expanded="true"]:not(:disabled)');
    if (button) {
        event.preventDefault();
        button.click();
        button.focus();
    }
});
