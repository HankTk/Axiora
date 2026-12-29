(() => {
    const selector = 'ax-popover > .popover:not([hidden])';
    function place(panel) {
        const anchor = panel.previousElementSibling.getBoundingClientRect();
        panel.style.position = 'fixed';
        const left = Math.min(anchor.left, innerWidth - panel.offsetWidth - 8);
        const above = anchor.top - panel.offsetHeight - 8;
        const below = anchor.bottom + 8;
        panel.style.left = Math.max(8, left) + 'px';
        const top = below + panel.offsetHeight <= innerHeight - 8 ? below : above;
        panel.style.top = Math.max(8, top) + 'px';
    }
    // A programmatic dismissal clicks the trigger to keep Java bindings in sync.
    let dismissing = false;
    function dismissOutside(event) {
        if (dismissing) return;
        dismissing = true;
        try {
            document.querySelectorAll(selector).forEach(panel => {
                if (!panel.parentElement.contains(event.target)) panel.previousElementSibling.click();
            });
        } finally {
            dismissing = false;
        }
    }
    document.addEventListener('click', dismissOutside, true);
    document.addEventListener('focusin', dismissOutside);
    document.addEventListener('keydown', event => {
        if (event.key !== 'Escape' || event.defaultPrevented) return;
        const panel = document.querySelector(selector);
        if (!panel) return;
        event.preventDefault();
        const trigger = panel.previousElementSibling;
        trigger.click();
        trigger.focus();
    });
    const reposition = () => document.querySelectorAll(selector).forEach(place);
    window.addEventListener('resize', reposition);
    document.addEventListener('scroll', reposition, true);
    new MutationObserver(reposition).observe(document.body, {
        subtree: true, childList: true, characterData: true, attributeFilter: ['hidden']
    });
    reposition();
})();
