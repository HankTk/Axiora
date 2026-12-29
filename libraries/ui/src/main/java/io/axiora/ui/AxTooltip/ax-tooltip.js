// The projected control keeps its own focus and any existing descriptions.
(() => {
    const selector = 'ax-tooltip';
    function parts(host) {
        return [host.querySelector(':scope > .target'), host.querySelector(':scope > .tooltip')];
    }
    function describe(host) {
        const [target, tip] = parts(host);
        const control = target?.querySelector('button, a[href], input, select, textarea, [tabindex]');
        if (!control || !tip) return;
        const ids = new Set((control.getAttribute('aria-describedby') || '').split(/\s+/).filter(Boolean));
        ids.add(tip.id);
        control.setAttribute('aria-describedby', Array.from(ids).join(' '));
    }
    function place(host) {
        const [target, tip] = parts(host);
        const box = target.getBoundingClientRect();
        const left = box.left + (box.width - tip.offsetWidth) / 2;
        tip.style.left = Math.max(8, Math.min(left, innerWidth - tip.offsetWidth - 8)) + 'px';
        const above = box.top - tip.offsetHeight - 6;
        const top = above >= 8 ? above : Math.min(box.bottom + 6, innerHeight - tip.offsetHeight - 8);
        tip.style.top = Math.max(8, top) + 'px';
    }
    function hide(host) {
        const [, tip] = parts(host);
        tip.hidden = true;
        tip.classList.remove('show');
    }
    function update(event) {
        const host = event.target.closest?.(selector);
        if (!host || host.contains(event.relatedTarget)) return;
        const [, tip] = parts(host);
        if (event.type === 'mouseover' || event.type === 'focusin') {
            if (!tip.textContent.trim()) return;
            tip.hidden = false;
            tip.classList.add('show');
            place(host);
        } else if (event.type === 'mouseout' ? !host.contains(document.activeElement) : !host.matches(':hover')) {
            hide(host);
        }
    }
    for (const name of ['mouseover', 'mouseout', 'focusin', 'focusout']) document.addEventListener(name, update);
    document.addEventListener('keydown', event => {
        if (event.key === 'Escape') document.querySelectorAll('ax-tooltip .tooltip.show')
            .forEach(tip => hide(tip.closest(selector)));
    });
    const reposition = () => document.querySelectorAll('ax-tooltip .tooltip.show')
        .forEach(tip => place(tip.closest(selector)));
    window.addEventListener('resize', reposition);
    document.addEventListener('scroll', reposition, true);
    new MutationObserver(records => {
        for (const record of records) {
            const host = record.target.parentElement?.closest(selector);
            if (host && record.type === 'characterData') {
                const [, tip] = parts(host);
                if (tip && !tip.hidden) tip.textContent.trim() ? place(host) : hide(host);
            }
            for (const node of record.addedNodes) {
                if (node.nodeType !== 1) continue;
                const owner = node.closest(selector);
                if (owner) describe(owner);
                node.querySelectorAll(selector).forEach(describe);
            }
        }
    }).observe(document.body, {childList: true, characterData: true, subtree: true});
    document.querySelectorAll(selector).forEach(describe);
})();
