// Java owns selection and visibility. Delegate keyboard and focus handling once per document.
(() => {
    const trigger = 'ax-dropdown .dropdown-toggle';
    const isOpen = button => button.getAttribute('aria-expanded') === 'true';
    const enabled = host => Array.from(host.querySelectorAll('.dropdown-item:not(:disabled)'));
    const closeOthers = target => {
        for (const button of document.querySelectorAll(trigger + '[aria-expanded="true"]')) {
            if (!button.closest('ax-dropdown').contains(target)) button.click();
        }
    };

    document.addEventListener('focusin', event => closeOthers(event.target));
    document.addEventListener('click', event => closeOthers(event.target), true);
    document.addEventListener('click', event => {
        const host = event.target.closest?.('ax-dropdown');
        if (!host) return;
        const button = host.querySelector('.dropdown-toggle');
        if (event.target.closest('.dropdown-item')) {
            button.focus();
        } else if (event.target.closest('.dropdown-toggle') && isOpen(button)) {
            const items = enabled(host);
            (items.find(item => item.getAttribute('aria-checked') === 'true') || items[0])?.focus();
        }
    });

    document.addEventListener('keydown', event => {
        const host = event.target.closest?.('ax-dropdown');
        if (!host || event.altKey || event.metaKey || event.ctrlKey) return;
        const button = host.querySelector('.dropdown-toggle');
        if (button.disabled) return;
        const key = event.key;
        if (key === 'Escape' && !isOpen(button)) return;
        if (!['Enter', ' ', 'Escape', 'ArrowDown', 'ArrowUp', 'Home', 'End'].includes(key)) return;
        event.preventDefault();
        event.stopPropagation();
        if (key === 'Escape') {
            button.click();
            button.focus();
        } else if (key === 'Enter' || key === ' ') {
            event.target.click();
        } else {
            if (!isOpen(button)) button.click();
            const items = enabled(host);
            if (!items.length) return;
            const index = items.indexOf(event.target);
            if (key === 'Home' || (key === 'ArrowDown' && index < 0)) items[0]?.focus();
            else if (key === 'End' || (key === 'ArrowUp' && index < 0)) items.at(-1)?.focus();
            else items[(index + (key === 'ArrowDown' ? 1 : -1) + items.length) % items.length]?.focus();
        }
    }, true);
})();
