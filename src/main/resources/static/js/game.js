/**
 * Active mission screen controller: submits guesses via AJAX, updates the
 * hint panel / attempts ring / history log without a page reload, and
 * drives the win/loss overlay (confetti or screen-shake) plus achievement
 * unlock toasts.
 */
(function () {
    const root = document.getElementById('gameRoot');
    if (!root) return;

    const gameId = root.dataset.gameId;
    const maxAttempts = parseInt(root.dataset.maxAttempts, 10);
    const RING_CIRCUMFERENCE = 326.7;

    const form = document.getElementById('guessForm');
    const input = document.getElementById('guessInput');
    const submitBtn = document.getElementById('guessSubmitBtn');
    const hintDisplay = document.getElementById('hintDisplay');
    const hintIcon = document.getElementById('hintIcon');
    const hintLabel = document.getElementById('hintLabel');
    const hintMessage = document.getElementById('hintMessage');
    const historyLog = document.getElementById('historyLog');
    const ringFg = document.getElementById('attemptsRingFg');
    const remainingLabel = document.getElementById('attemptsRemainingLabel');

    const HINT_ICONS = {
        TOO_HIGH: 'bi-arrow-up-circle-fill',
        TOO_LOW: 'bi-arrow-down-circle-fill',
        VERY_CLOSE: 'bi-radar',
        CRITICAL_RANGE: 'bi-exclamation-triangle-fill',
        CORRECT: 'bi-unlock-fill'
    };
    const HINT_LABELS = {
        TOO_HIGH: 'TOO HIGH',
        TOO_LOW: 'TOO LOW',
        VERY_CLOSE: 'VERY CLOSE',
        CRITICAL_RANGE: 'CRITICAL RANGE',
        CORRECT: 'ACCESS GRANTED'
    };
    const HINT_MESSAGES = {
        TOO_HIGH: 'The signal weakens above this value.',
        TOO_LOW: 'The signal weakens below this value.',
        VERY_CLOSE: 'Firewall integrity dropping fast!',
        CRITICAL_RANGE: 'You are inside the breach radius!',
        CORRECT: 'System breached successfully.'
    };

    updateRing(parseInt(root.dataset.attemptsUsed, 10) || 0);

    // If the mission was already finished (page reload / back button), show the overlay immediately.
    if (root.dataset.result && root.dataset.result !== 'IN_PROGRESS') {
        showOutcome(
            root.dataset.result === 'WON',
            root.dataset.revealedCode ? parseInt(root.dataset.revealedCode, 10) : null,
            root.dataset.xpEarned ? parseInt(root.dataset.xpEarned, 10) : 0
        );
    }

    if (form) {
        form.addEventListener('submit', (e) => {
            e.preventDefault();
            const value = parseInt(input.value, 10);
            if (Number.isNaN(value)) {
                input.classList.add('ch-shake');
                setTimeout(() => input.classList.remove('ch-shake'), 400);
                return;
            }
            submitGuess(value);
        });
    }

    function submitGuess(value) {
        submitBtn.disabled = true;
        input.disabled = true;
        if (window.ChSound) window.ChSound.transmit();

        fetch(`/game/${gameId}/guess`, {
            method: 'POST',
            headers: csrfHeaders(),
            body: JSON.stringify({ value })
        })
            .then(async (res) => {
                const data = await res.json();
                if (!res.ok) throw new Error(data.error || 'Transmission failed.');
                return data;
            })
            .then(handleGuessResponse)
            .catch((err) => {
                hintLabel.textContent = 'TRANSMISSION ERROR';
                hintMessage.textContent = err.message;
                input.classList.add('ch-shake');
                setTimeout(() => input.classList.remove('ch-shake'), 400);
            })
            .finally(() => {
                input.value = '';
                const finished = root.dataset.finished === 'true';
                submitBtn.disabled = finished;
                input.disabled = finished;
                if (!finished) input.focus();
            });
    }

    function handleGuessResponse(data) {
        const state = data.state;
        const hint = data.hint;
        appendHistoryRow(state.guesses[state.guesses.length - 1]);
        applyHint(hint);
        updateRing(state.attemptsUsed);

        if (hint === 'TOO_HIGH' && window.ChSound) window.ChSound.hintHigh();
        if (hint === 'TOO_LOW' && window.ChSound) window.ChSound.hintLow();
        if ((hint === 'VERY_CLOSE' || hint === 'CRITICAL_RANGE') && window.ChSound) window.ChSound.hintClose();

        if (state.result !== 'IN_PROGRESS') {
            root.dataset.finished = 'true';
            const won = state.result === 'WON';
            setTimeout(() => showOutcome(won, state.revealedCode, state.xpEarned), won ? 500 : 250);

            if (data.newAchievements && data.newAchievements.length > 0) {
                queueAchievementToasts(data.newAchievements, won ? 1600 : 900);
            }
        }
    }

    function applyHint(hint) {
        const key = hint.toLowerCase();
        hintDisplay.dataset.state = key;
        hintDisplay.classList.remove('ch-hint-pulse');
        void hintDisplay.offsetWidth; // restart animation
        hintDisplay.classList.add('ch-hint-pulse');
        hintIcon.className = 'bi ' + (HINT_ICONS[hint] || 'bi-question-diamond-fill') + ' ch-hint-icon';
        hintLabel.textContent = HINT_LABELS[hint] || hint;
        hintMessage.textContent = HINT_MESSAGES[hint] || '';
    }

    function appendHistoryRow(guessView) {
        const row = document.createElement('div');
        row.className = 'ch-history-row ch-pop-in';
        row.dataset.hint = guessView.hint;
        row.innerHTML = `
            <span class="ch-history-attempt">#${guessView.attemptNumber}</span>
            <span class="ch-history-value">${guessView.value}</span>
            <span class="ch-history-hint">${(HINT_LABELS[guessView.hint] || guessView.hint)}</span>
        `;
        historyLog.appendChild(row);
        historyLog.scrollTop = historyLog.scrollHeight;
    }

    function updateRing(attemptsUsed) {
        const remaining = maxAttempts - attemptsUsed;
        remainingLabel.textContent = remaining;
        const fraction = remaining / maxAttempts;
        ringFg.style.strokeDashoffset = (RING_CIRCUMFERENCE * (1 - fraction)).toFixed(1);

        let color = 'var(--ch-cyan)';
        if (fraction <= 0.3) color = 'var(--ch-red)';
        else if (fraction <= 0.6) color = 'var(--ch-orange)';
        ringFg.style.stroke = color;
        ringFg.style.color = color;
    }

    function showOutcome(won, revealedCode, xpEarned) {
        const overlay = document.getElementById('outcomeOverlay');
        const title = document.getElementById('outcomeTitle');
        const sub = document.getElementById('outcomeSub');
        const codeEl = document.getElementById('outcomeCode');
        const iconEl = document.getElementById('outcomeIcon');

        overlay.classList.remove('ch-win', 'ch-loss');
        overlay.classList.add(won ? 'ch-win' : 'ch-loss');
        iconEl.className = 'bi ch-outcome-icon ' + (won ? 'bi-patch-check-fill' : 'bi-x-octagon-fill');

        if (won) {
            title.textContent = 'SYSTEM BREACHED';
            sub.textContent = xpEarned ? `Mission complete. +${xpEarned} XP earned.` : 'Mission complete.';
            if (window.ChSound) window.ChSound.success();
            launchConfetti();
        } else {
            title.textContent = 'MISSION FAILED';
            sub.textContent = 'Attempts exhausted. The system held its ground.';
            document.body.classList.add('ch-screen-shake');
            setTimeout(() => document.body.classList.remove('ch-screen-shake'), 600);
            if (window.ChSound) window.ChSound.failure();
        }
        codeEl.textContent = revealedCode ? `SECRET CODE: ${revealedCode}` : '';
        overlay.classList.add('ch-visible');
    }

    function queueAchievementToasts(achievements, initialDelay) {
        achievements.forEach((a, i) => {
            setTimeout(() => showAchievementToast(a), initialDelay + i * 2600);
        });
    }

    function showAchievementToast(achievement) {
        const toast = document.getElementById('achievementToast');
        const titleEl = document.getElementById('achievementToastTitle');
        titleEl.textContent = achievement.title;
        toast.classList.add('ch-show');
        if (window.ChSound) window.ChSound.achievement();
        setTimeout(() => toast.classList.remove('ch-show'), 2300);
    }

    function launchConfetti() {
        const canvas = document.getElementById('confettiCanvas');
        if (!canvas) return;
        const ctx = canvas.getContext('2d');
        canvas.width = window.innerWidth;
        canvas.height = window.innerHeight;

        const colors = ['#3b82f6', '#a855f7', '#22d3ee', '#ec4899', '#34d399', '#fbbf24'];
        const pieces = Array.from({ length: 140 }, () => ({
            x: Math.random() * canvas.width,
            y: -20 - Math.random() * canvas.height * 0.4,
            w: Math.random() * 8 + 4,
            h: Math.random() * 12 + 6,
            vy: Math.random() * 3 + 2,
            vx: (Math.random() - 0.5) * 2,
            rot: Math.random() * 360,
            vr: (Math.random() - 0.5) * 10,
            color: colors[Math.floor(Math.random() * colors.length)]
        }));

        let frame = 0;
        const maxFrames = 220;

        function draw() {
            ctx.clearRect(0, 0, canvas.width, canvas.height);
            pieces.forEach((p) => {
                p.x += p.vx;
                p.y += p.vy;
                p.rot += p.vr;
                ctx.save();
                ctx.translate(p.x, p.y);
                ctx.rotate((p.rot * Math.PI) / 180);
                ctx.fillStyle = p.color;
                ctx.fillRect(-p.w / 2, -p.h / 2, p.w, p.h);
                ctx.restore();
            });
            frame++;
            if (frame < maxFrames) {
                requestAnimationFrame(draw);
            } else {
                ctx.clearRect(0, 0, canvas.width, canvas.height);
            }
        }
        requestAnimationFrame(draw);
    }
})();
