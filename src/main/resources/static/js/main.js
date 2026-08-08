/**
 * Global page behaviors shared across every authenticated screen:
 * button ripple effect, animated counters, sound-toggle button wiring,
 * and the settings sound switch on the profile page.
 */
document.addEventListener('DOMContentLoaded', () => {

    // ---- Animated loading screen -------------------------------------------
    const loadingScreen = document.getElementById('chLoadingScreen');
    if (loadingScreen) {
        setTimeout(() => loadingScreen.classList.add('ch-hidden'), 450);
    }

    // ---- Button ripple effect -------------------------------------------
    document.addEventListener('click', (e) => {
        const btn = e.target.closest('.ch-btn, .ch-icon-btn');
        if (!btn) return;
        if (window.ChSound) window.ChSound.click();

        const rect = btn.getBoundingClientRect();
        const ripple = document.createElement('span');
        const size = Math.max(rect.width, rect.height);
        ripple.className = 'ch-ripple';
        ripple.style.width = ripple.style.height = size + 'px';
        ripple.style.left = (e.clientX - rect.left - size / 2) + 'px';
        ripple.style.top = (e.clientY - rect.top - size / 2) + 'px';
        btn.style.position = btn.style.position || 'relative';
        btn.appendChild(ripple);
        setTimeout(() => ripple.remove(), 650);
    });

    // ---- Animated counters ------------------------------------------------
    document.querySelectorAll('.ch-counter').forEach((el) => {
        const raw = el.textContent.trim();
        const numericMatch = raw.match(/-?\d+(\.\d+)?/);
        if (!numericMatch) return;
        const target = parseFloat(numericMatch[0]);
        const suffix = raw.replace(numericMatch[0], '');
        const duration = 900;
        const start = performance.now();

        function step(now) {
            const progress = Math.min(1, (now - start) / duration);
            const eased = 1 - Math.pow(1 - progress, 3);
            const value = target * eased;
            el.textContent = (Number.isInteger(target) ? Math.round(value) : value.toFixed(2)) + suffix;
            if (progress < 1) requestAnimationFrame(step);
        }
        requestAnimationFrame(step);
    });

    // ---- Sidebar sound toggle ----------------------------------------------
    const soundBtn = document.getElementById('soundToggleBtn');
    if (soundBtn) {
        updateSoundIcon(soundBtn, window.ChSound ? window.ChSound.isEnabled() : true);
        soundBtn.addEventListener('click', () => {
            fetch('/settings/sound', {
                method: 'POST',
                headers: csrfHeaders()
            }).then(r => r.json()).then(data => {
                if (window.ChSound) {
                    window.ChSound.setEnabled(data.soundEnabled);
                    window.ChSound.toggle();
                }
                updateSoundIcon(soundBtn, data.soundEnabled);
            }).catch(() => {});
        });
    }

    // ---- Profile page sound switch -----------------------------------------
    const settingToggle = document.getElementById('soundSettingToggle');
    if (settingToggle) {
        settingToggle.addEventListener('change', () => {
            fetch('/settings/sound', { method: 'POST', headers: csrfHeaders() })
                .then(r => r.json())
                .then(data => {
                    if (window.ChSound) window.ChSound.setEnabled(data.soundEnabled);
                });
        });
    }

    function updateSoundIcon(btn, enabled) {
        btn.innerHTML = enabled
            ? '<i class="bi bi-volume-up-fill"></i>'
            : '<i class="bi bi-volume-mute-fill"></i>';
    }
});

/** Builds the header object required for a CSRF-protected AJAX POST. */
function csrfHeaders(extra) {
    const token = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
    const header = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
    const headers = Object.assign({ 'Content-Type': 'application/json' }, extra || {});
    if (token && header) headers[header] = token;
    return headers;
}
