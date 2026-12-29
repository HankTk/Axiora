(() => {
    const selector = 'ax-toast .toast[data-ax-delay]';
    const timers = new Map();
    function stop(toast) {
        clearTimeout(timers.get(toast));
        timers.delete(toast);
    }
    function start(toast) {
        stop(toast);
        const delay = Number(toast.dataset.axDelay);
        if (!toast.isConnected || !(delay > 0) || toast.matches(':hover') || toast.contains(document.activeElement)) return;
        timers.set(toast, setTimeout(() => {
            timers.delete(toast);
            if (toast.isConnected) toast.querySelector('ax-close-button button')?.click();
        }, delay));
    }
    function interact(event) {
        const toast = event.target.closest?.(selector);
        if (!toast || toast.contains(event.relatedTarget)) return;
        if (event.type === 'mouseover' || event.type === 'focusin') stop(toast);
        else queueMicrotask(() => start(toast));
    }
    for (const name of ['mouseover', 'mouseout', 'focusin', 'focusout']) document.addEventListener(name, interact);
    new MutationObserver(records => {
        for (const toast of timers.keys()) if (!toast.isConnected) stop(toast);
        for (const record of records) {
            if (record.type === 'attributes' && record.target.matches(selector)) start(record.target);
            for (const node of record.addedNodes) {
                if (node.nodeType !== 1) continue;
                if (node.matches(selector)) start(node);
                node.querySelectorAll(selector).forEach(start);
            }
        }
    }).observe(document.body, {
        subtree: true, childList: true, attributeFilter: ['data-ax-delay', 'data-ax-revision']
    });
    document.querySelectorAll(selector).forEach(start);
})();
