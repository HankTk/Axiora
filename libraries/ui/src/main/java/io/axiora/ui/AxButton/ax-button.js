// Bootstrap handles clicks in capture phase, before the Java click binding.
(() => {
    const Button = window.bootstrap?.Button;
    if (!Button) return;
    const selector = 'ax-button > [data-bs-toggle="button"]';
    document.addEventListener('click', event => {
        event.target.closest(selector)?.dispatchEvent(new Event('axmanaged'));
    }, true);
    new MutationObserver(records => {
        for (const record of records) {
            const el = record.target;
            if (record.type === 'attributes' && el.matches(selector) && el.isConnected) {
                el.dispatchEvent(new Event(el.getAttribute('aria-pressed') === 'true' ? 'axpressed' : 'axreleased'));
            }
            for (const node of record.removedNodes) {
                if (node.nodeType !== 1 || node.isConnected) continue;
                Button.getInstance(node)?.dispose();
                node.querySelectorAll(selector).forEach(button => Button.getInstance(button)?.dispose());
            }
        }
    }).observe(document.body, {subtree: true, childList: true, attributeFilter: ['aria-pressed']});
})();
