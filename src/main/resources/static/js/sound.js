/**
 * Lightweight sound-effect engine built on the Web Audio API oscillator —
 * no external audio files required. Exposes window.ChSound with a small
 * set of named cues used across the game (click, success, fail, level-up,
 * alert). Respects the user's sound preference stored on <body data-sound>
 * or window.CH_SOUND_ENABLED, and can be toggled live via the sidebar button.
 */
window.ChSound = (function () {
    let ctx = null;
    let enabled = window.CH_SOUND_ENABLED !== false;

    function ensureContext() {
        if (!ctx) {
            const AudioContextClass = window.AudioContext || window.webkitAudioContext;
            if (!AudioContextClass) return null;
            ctx = new AudioContextClass();
        }
        if (ctx.state === 'suspended') ctx.resume();
        return ctx;
    }

    function tone(freq, duration, type, volume, delay) {
        if (!enabled) return;
        const audioCtx = ensureContext();
        if (!audioCtx) return;
        const start = audioCtx.currentTime + (delay || 0);

        const osc = audioCtx.createOscillator();
        const gain = audioCtx.createGain();
        osc.type = type || 'sine';
        osc.frequency.setValueAtTime(freq, start);
        gain.gain.setValueAtTime(0, start);
        gain.gain.linearRampToValueAtTime(volume || 0.15, start + 0.01);
        gain.gain.exponentialRampToValueAtTime(0.0001, start + duration);

        osc.connect(gain);
        gain.connect(audioCtx.destination);
        osc.start(start);
        osc.stop(start + duration + 0.02);
    }

    return {
        setEnabled(value) { enabled = value; },
        isEnabled() { return enabled; },
        click() { tone(520, 0.06, 'square', 0.06); },
        toggle() { tone(660, 0.08, 'sine', 0.1); },
        transmit() { tone(880, 0.08, 'sawtooth', 0.08); },
        hintHigh() { tone(300, 0.15, 'triangle', 0.1); },
        hintLow() { tone(220, 0.15, 'triangle', 0.1); },
        hintClose() { tone(700, 0.12, 'sine', 0.12); tone(900, 0.12, 'sine', 0.1, 0.08); },
        success() {
            [523, 659, 784, 1046].forEach((f, i) => tone(f, 0.28, 'triangle', 0.12, i * 0.09));
        },
        failure() {
            [400, 300, 200].forEach((f, i) => tone(f, 0.3, 'sawtooth', 0.12, i * 0.12));
        },
        levelUp() {
            [440, 554, 659, 880].forEach((f, i) => tone(f, 0.22, 'square', 0.09, i * 0.07));
        },
        achievement() {
            [660, 880, 1108].forEach((f, i) => tone(f, 0.2, 'sine', 0.13, i * 0.08));
        }
    };
})();
