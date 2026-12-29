/*
 * Axiora | bootstrap-init.js
 * Keeps opt-in Bootstrap components in sync with dynamic templates and translations.
 */

(() =>
{
    "use strict";

    const root = document.getElementById("axiora-root");
    const selector = '[data-bs-toggle="tooltip"], [data-bs-toggle="popover"]';
    const plugins = new Map([
        ["tooltip", bootstrap.Tooltip],
        ["popover", bootstrap.Popover]
    ]);

    function update(element)
    {
        for (const plugin of plugins.values())
        {
            plugin.getInstance(element)?.dispose();
        }
        if (root.contains(element))
        {
            plugins.get(element.dataset.bsToggle)?.getOrCreateInstance(element);
        }
    }

    function collect(node, targets)
    {
        if (node.nodeType !== Node.ELEMENT_NODE)
        {
            return;
        }
        if (node.matches(selector))
        {
            targets.add(node);
        }
        node.querySelectorAll(selector).forEach(element => targets.add(element));
    }

    const observer = new MutationObserver(records =>
    {
        const targets = new Set();
        for (const record of records)
        {
            if (record.type === "attributes")
            {
                targets.add(record.target);
            }
            else
            {
                record.removedNodes.forEach(node => collect(node, targets));
                record.addedNodes.forEach(node => collect(node, targets));
            }
        }
        targets.forEach(update);
    });

    observer.observe(root,
    {
        subtree: true,
        childList: true,
        attributeFilter: ["data-bs-title", "data-bs-content", "data-bs-toggle"]
    });
    root.querySelectorAll(selector).forEach(update);
})();
