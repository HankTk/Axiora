// Keep Bootstrap's modal instance and Axiora's open binding in sync in both directions.
(() => {
    const Modal = window.bootstrap?.Modal;
    if (!Modal) return;
    const selector = 'ax-modal > .modal';
    const states = new Map();
    function attach(el) {
        const state = { phase: 'hidden', opener: null, pending: null };
        states.set(el, state);
        const emit = name => el.dispatchEvent(new Event(name));
        const transition = (event, phase, cancelled) => {
            state.phase = phase;
            queueMicrotask(() => {
                if (event.defaultPrevented) {
                    state.phase = cancelled;
                    emit(cancelled === 'shown' ? 'axopened' : 'axclosed');
                }
            });
        };
        const events = {
            'show.bs.modal': event => {
                state.opener = event.relatedTarget || document.activeElement;
                transition(event, 'showing', 'hidden');
            },
            'hide.bs.modal': event => transition(event, 'hiding', 'shown'),
            'shown.bs.modal': () => {
                state.phase = 'shown';
                if (!el.matches(selector) || !el.isConnected || state.pending === false) {
                    state.pending = null;
                    Modal.getInstance(el)?.hide();
                    return;
                }
                state.pending = null;
                emit('axshown');
            },
            'hidden.bs.modal': () => {
                state.phase = 'hidden';
                if (!el.isConnected || !el.matches(selector)) {
                    dispose(el);
                    if (el.parentElement === document.body) el.remove();
                    return;
                }
                if (state.pending === true) {
                    state.pending = null;
                    Modal.getOrCreateInstance(el).show();
                    return;
                }
                state.pending = null;
                emit('axhidden');
                if (state.opener?.isConnected && !document.querySelector('.modal.show')) state.opener.focus();
                state.opener = null;
            },
            'hidePrevented.bs.modal': () => emit('axprevented')
        };
        for (const [name, listener] of Object.entries(events)) el.addEventListener(name, listener);
        state.remove = () => {
            for (const [name, listener] of Object.entries(events)) el.removeEventListener(name, listener);
        };
        return state;
    }
    function dispose(el) {
        states.get(el)?.remove();
        states.delete(el);
        Modal.getInstance(el)?.dispose();
    }
    function update(el) {
        if (!el.isConnected || !el.matches(selector)) return;
        const state = states.get(el) || attach(el);
        const open = el.dataset.axOpen === 'true';
        if (state.phase === 'showing' || state.phase === 'hiding') {
            state.pending = open;
        } else if (open && state.phase === 'hidden') {
            Modal.getOrCreateInstance(el).show();
        } else if (!open && state.phase === 'shown') {
            Modal.getInstance(el)?.hide();
        }
    }
    new MutationObserver(records => {
        const added = new Set();
        for (const record of records) {
            if (record.type === 'attributes' && record.target.matches(selector)) {
                const el = record.target;
                if (record.attributeName !== 'data-ax-open' && states.get(el)?.phase === 'hidden') {
                    Modal.getInstance(el)?.dispose();
                }
                added.add(el);
            }
            for (const node of record.addedNodes) {
                if (node.nodeType !== 1) continue;
                if (node.matches(selector)) added.add(node);
                node.querySelectorAll(selector).forEach(el => added.add(el));
            }
        }
        for (const [el, state] of states) {
            if (el.isConnected && el.matches(selector)) continue;
            if (state.phase === 'hidden') dispose(el);
            else if (state.phase === 'shown') Modal.getInstance(el)?.hide();
        }
        added.forEach(update);
    }).observe(document.body, {childList: true, subtree: true,
        attributeFilter: ['data-ax-open', 'data-bs-backdrop', 'data-bs-keyboard', 'data-bs-focus']});
    document.querySelectorAll(selector).forEach(update);
})();
