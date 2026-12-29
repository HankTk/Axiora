// No autoplay. Native buttons retain focus when the active slide changes.
document.addEventListener('keydown', event => {
    const carousel = event.target.closest?.('ax-carousel .carousel');
    if (!carousel || event.defaultPrevented || event.altKey || event.ctrlKey || event.metaKey) return;
    if (event.key !== 'ArrowLeft' && event.key !== 'ArrowRight') return;
    const forward = (event.key === 'ArrowRight') !== (getComputedStyle(carousel).direction === 'rtl');
    event.preventDefault();
    carousel.querySelector(forward ? '.next' : '.previous')?.click();
});
