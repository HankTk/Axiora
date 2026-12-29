// Bootstrap owns active classes, focus, transitions and cancellable tab events.
(() => {
    const Tab = window.bootstrap?.Tab;
    if (!Tab) return;
    const selector = 'ax-tabs > [role="tablist"]';
    const ready = new WeakSet();
    function update(list) {
        if (!list.isConnected || !list.hasAttribute("data-ax-selected")) return;
        const tabs = Array.from(list.children);
        const panes = list.nextElementSibling?.children || [];
        const index = Number(list.dataset.axSelected);
        const initial = !ready.has(list);
        if (initial) {
            ready.add(list);
            list.dispatchEvent(new Event('axready'));
        }
        tabs.forEach((tab, i) => {
            const panel = tab.getAttribute('aria-controls');
            tab.dataset.bsToggle = 'tab';
            if (panel && panes[i]) {
                const pane = panes[i];
                pane.id = panel;
                pane.classList.add('tab-pane');
                pane.classList.toggle('fade', list.dataset.axFade === 'true');
                pane.setAttribute('role', 'tabpanel');
                pane.setAttribute('aria-labelledby', tab.id);
                if (!pane.hasAttribute('tabindex')) pane.tabIndex = 0;
                tab.dataset.bsTarget = '#' + panel;
            } else {
                tab.removeAttribute('data-bs-target');
            }
        });
        const current = tabs.find(tab => tab.classList.contains('active'));
        if (initial || !current || index < 0) {
            tabs.forEach((tab, i) => {
                tab.classList.toggle('active', i === index);
                tab.tabIndex = i === index ? 0 : -1;
                tab.setAttribute('aria-selected', String(i === index));
            });
        }
        for (const tab of tabs) Tab.getOrCreateInstance(tab);
        if (!initial && current && index >= 0 && current !== tabs[index]) {
            Tab.getOrCreateInstance(tabs[index]).show();
            if (!tabs[index].classList.contains('active')) current.dispatchEvent(new Event('axselected'));
        }
        Array.from(panes).forEach((pane, i) => {
            if (!pane.classList.contains('tab-pane')) return;
            const active = !!tabs[i]?.classList.contains('active');
            pane.classList.toggle('active', active);
            if (initial || !current || current === tabs[index] || index < 0 || !pane.classList.contains('fade')) pane.classList.toggle('show', active);
        });
    }
    document.addEventListener('shown.bs.tab', event => {
        if (event.target.parentElement?.matches(selector)) event.target.dispatchEvent(new Event('axselected'));
    });
    new MutationObserver(records => {
        const dirty = new Set();
        for (const record of records) {
            const el = record.target;
            if (el.matches?.(selector)) dirty.add(el);
            if (el.matches?.('ax-tabs > .tab-content')) dirty.add(el.previousElementSibling);
            if (el.parentElement?.matches(selector) && record.type === 'attributes') dirty.add(el.parentElement);
            for (const node of record.addedNodes) {
                if (node.nodeType !== 1) continue;
                if (node.matches(selector)) dirty.add(node);
                node.querySelectorAll(selector).forEach(list => dirty.add(list));
            }
            for (const node of record.removedNodes) {
                if (node.nodeType !== 1 || node.isConnected) continue;
                if (node.matches('[role=tab]')) Tab.getInstance(node)?.dispose();
                node.querySelectorAll('[role=tab]').forEach(tab => Tab.getInstance(tab)?.dispose());
            }
        }
        for (const list of dirty) if (list) update(list);
    }).observe(document.body, {subtree: true, childList: true,
        attributeFilter: ['data-ax-selected', 'data-ax-fade', 'aria-controls', 'disabled']});
    document.querySelectorAll(selector).forEach(update);
})();
