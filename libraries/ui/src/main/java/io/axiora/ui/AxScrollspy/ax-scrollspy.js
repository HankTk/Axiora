// Use document delegation so route changes never leave listeners on detached sections.
(() => {
    function visible(view) {
        const sections = view.children;
        let index = 0;
        while (index + 1 < sections.length && sections[index + 1].offsetTop <= view.scrollTop + 1) index++;
        return index;
    }
    function align(spy) {
        const view = spy.querySelector('.viewport');
        const index = Number(spy.dataset.axSection);
        if (!view?.children[index]) return;
        spy.querySelectorAll('.nav-link').forEach((button, i) => {
            if (i === index) button.setAttribute('aria-current', 'location');
            else button.removeAttribute('aria-current');
        });
        // A scroll-driven change must not snap the viewport back to the heading.
        if (view.clientHeight && visible(view) !== index) view.scrollTop = view.children[index].offsetTop;
    }
    document.addEventListener('scroll', event => {
        const view = event.target;
        if (!view.matches?.('ax-scrollspy .viewport') || !view.clientHeight) return;
        const spy = view.parentElement;
        const index = visible(view);
        if (index !== Number(spy.dataset.axSection)) {
            spy.querySelectorAll('.nav-link')[index]?.dispatchEvent(new Event('axactivate'));
        }
    }, true);
    document.addEventListener('click', event => {
        const button = event.target.closest?.('ax-scrollspy .nav-link');
        if (!button) return;
        const view = button.closest('.spy').querySelector('.viewport');
        const section = document.getElementById(button.getAttribute('aria-controls'));
        if (section) view.scrollTop = section.offsetTop;
    });
    const selector = 'ax-scrollspy .spy';
    new MutationObserver(records => {
        const changed = new Set();
        for (const record of records) {
            const owner = record.target.closest?.(selector);
            if (owner) changed.add(owner);
            if (record.attributeName === 'hidden') record.target.querySelectorAll(selector).forEach(el => changed.add(el));
            for (const node of record.addedNodes) {
                if (node.nodeType !== 1) continue;
                if (node.matches(selector)) changed.add(node);
                node.querySelectorAll(selector).forEach(el => changed.add(el));
            }
        }
        changed.forEach(align);
    }).observe(document.body, {childList: true, subtree: true, attributeFilter: ['data-ax-section', 'hidden']});
    window.addEventListener('resize', () => document.querySelectorAll(selector).forEach(align));
    document.querySelectorAll(selector).forEach(align);
})();
