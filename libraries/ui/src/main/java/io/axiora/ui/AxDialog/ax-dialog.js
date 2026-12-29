// Load once through the root component's globalScriptUrls.
(() => {
    const selector = 'ax-dialog [data-ax-dialog]';
    let active;
    let previous;
    const focusDialog = () => {
        const dialog = document.querySelector(selector);
        if (dialog === active) return;
        if (dialog) {
            if (!active) previous = document.activeElement;
            active = dialog;
            active.querySelector('button').focus();
        } else {
            active = null;
            if (previous?.isConnected) previous.focus();
            previous = null;
        }
    };
    new MutationObserver(records => {
        if (active && !active.isConnected) return focusDialog();
        for (const record of records) {
            for (const node of record.addedNodes) {
                if (node.nodeType === 1 && (node.matches(selector) || node.querySelector(selector))) {
                    return focusDialog();
                }
            }
        }
    }).observe(document.body, {childList: true, subtree: true});
    document.addEventListener('keydown', event => {
        if (!active) return;
        const buttons = active.querySelectorAll('button');
        if (event.key === 'Escape') {
            event.preventDefault();
            buttons[0].click();
        } else if (event.key === 'Tab') {
            event.preventDefault();
            const index = Array.from(buttons).indexOf(document.activeElement);
            buttons[(index + (event.shiftKey ? -1 : 1) + buttons.length) % buttons.length].focus();
        }
    }, true);
    focusDialog();
})();
