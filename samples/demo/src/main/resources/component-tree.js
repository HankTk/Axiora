// Reveal the active link without scrolling the page or moving keyboard focus.
(() =>
{
    const root = document.getElementById("axiora-root");
    function fitList(tree)
    {
        if (tree && window.innerWidth > 991)
        {
            tree.style.setProperty("--list-top", tree.getBoundingClientRect().top + "px");
        }
    }

    function revealSelection()
    {
        const tree = document.getElementById("component-tree");
        fitList(tree);
        const link = tree?.querySelector('[aria-current="page"]');
        if (!link || !tree.clientHeight)
        {
            return;
        }
        const bounds = tree.getBoundingClientRect();
        const item = link.getBoundingClientRect();
        if (item.top < bounds.top)
        {
            tree.scrollTop += item.top - bounds.top;
        }
        else if (item.bottom > bounds.bottom)
        {
            tree.scrollTop += item.bottom - bounds.bottom;
        }
    }

    const observer = new MutationObserver(records =>
    {
        if (records.some(record => record.target.matches?.("router-outlet") ||
            record.target.closest?.(".component-nav")))
        {
            revealSelection();
        }
    });
    window.addEventListener("scroll", () => fitList(document.getElementById("component-tree")), { passive: true });
    window.addEventListener("resize", revealSelection);
    observer.observe(root,
    {
        subtree: true,
        childList: true,
        attributeFilter: ["aria-current", "aria-expanded", "hidden"]
    });
})();
