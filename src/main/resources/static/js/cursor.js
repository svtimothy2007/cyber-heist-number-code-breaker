/**
 * Custom cyberpunk cursor: a tight dot that tracks the mouse exactly and a
 * looser ring that eases toward it, giving a subtle "targeting reticle"
 * feel. No-ops gracefully on touch devices (CSS hides the elements there).
 */
(function () {
    const dot = document.querySelector('.ch-cursor-dot');
    const ring = document.querySelector('.ch-cursor-ring');
    if (!dot || !ring) return;

    let mouseX = window.innerWidth / 2;
    let mouseY = window.innerHeight / 2;
    let ringX = mouseX;
    let ringY = mouseY;

    document.addEventListener('mousemove', (e) => {
        mouseX = e.clientX;
        mouseY = e.clientY;
        dot.style.left = mouseX + 'px';
        dot.style.top = mouseY + 'px';
    });

    document.addEventListener('mousedown', () => ring.style.transform = 'translate(-50%, -50%) scale(0.75)');
    document.addEventListener('mouseup', () => ring.style.transform = 'translate(-50%, -50%) scale(1)');

    function animateRing() {
        ringX += (mouseX - ringX) * 0.16;
        ringY += (mouseY - ringY) * 0.16;
        ring.style.left = ringX + 'px';
        ring.style.top = ringY + 'px';
        requestAnimationFrame(animateRing);
    }
    requestAnimationFrame(animateRing);

    // Grow the ring slightly over interactive elements.
    document.addEventListener('mouseover', (e) => {
        if (e.target.closest('a, button, input, .ch-diff-card, .form-check-input')) {
            ring.style.width = '48px';
            ring.style.height = '48px';
        }
    });
    document.addEventListener('mouseout', (e) => {
        if (e.target.closest('a, button, input, .ch-diff-card, .form-check-input')) {
            ring.style.width = '34px';
            ring.style.height = '34px';
        }
    });
})();
