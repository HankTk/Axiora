// Only an open drawer owns the keyboard listeners and scroll lock.
(() => {
    let active;
    let previous;
    let overflow;
    const focusable = 'a[href], button, input, select, textarea, [tabindex]';
    // WebKit may leave focus on the page when a pointer activates a button.
    let opener;
    document.addEventListener('click', event => {
        if (active) return;
        opener = event.target.closest?.(focusable);
        if (opener) setTimeout(() => { opener = null; }, 0);
    }, true);
    function controls() {
        return Array.from(active.querySelectorAll(focusable))
            .filter(el => el.tabIndex >= 0 && !el.matches(':disabled') && el.getClientRects().length);
    }
    function focusFirst() {
        (controls()[0] || active).focus();
    }
    function constrain(event) {
        if (!active.contains(event.target) && !document.querySelector('[data-ax-dialog]')) focusFirst();
    }
    function keydown(event) {
        if (event.defaultPrevented || document.querySelector('[data-ax-dialog]')) return;
        if (event.key === 'Escape') {
            event.preventDefault();
            active.querySelector('.offcanvas-header button').click();
        } else if (event.key === 'Tab') {
            const items = controls();
            const index = items.indexOf(document.activeElement);
            if (index < 0 || (event.shiftKey ? index === 0 : index === items.length - 1)) {
                event.preventDefault();
                (items[event.shiftKey ? items.length - 1 : 0] || active).focus();
            }
        }
    }
    function sync() {
        const next = Array.from(document.querySelectorAll('ax-offcanvas > .offcanvas:not([hidden])'))
            .find(el => !el.closest('[hidden]'));
        if (next === active) return;
        if (active) {
            document.removeEventListener('keydown', keydown);
            document.removeEventListener('focusin', constrain);
            document.body.style.overflow = overflow;
            if (previous?.isConnected) previous.focus();
            previous = null;
        }
        active = next;
        if (!active) return;
        previous = opener?.isConnected ? opener : document.activeElement;
        overflow = document.body.style.overflow;
        document.body.style.overflow = 'hidden';
        document.addEventListener('keydown', keydown);
        document.addEventListener('focusin', constrain);
        focusFirst();
    }
    new MutationObserver(sync).observe(document.body, {childList: true, subtree: true, attributeFilter: ['hidden']});
    sync();
})();
