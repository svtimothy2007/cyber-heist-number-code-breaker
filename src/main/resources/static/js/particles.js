/**
 * Subtle floating background particles rendered on a full-screen canvas.
 * Purely decorative and paused when the tab is hidden to save CPU.
 */
(function () {
    const canvas = document.getElementById('particlesCanvas');
    if (!canvas) return;
    const ctx = canvas.getContext('2d');

    let particles = [];
    let width, height;
    let running = true;

    const COLORS = ['rgba(59,130,246,', 'rgba(168,85,247,', 'rgba(34,211,238,', 'rgba(236,72,153,'];

    function resize() {
        width = canvas.width = window.innerWidth;
        height = canvas.height = window.innerHeight;
    }

    function createParticles() {
        const count = Math.min(60, Math.floor((width * height) / 22000));
        particles = Array.from({ length: count }, () => ({
            x: Math.random() * width,
            y: Math.random() * height,
            r: Math.random() * 2 + 0.6,
            vx: (Math.random() - 0.5) * 0.18,
            vy: (Math.random() - 0.5) * 0.18,
            alpha: Math.random() * 0.5 + 0.15,
            color: COLORS[Math.floor(Math.random() * COLORS.length)]
        }));
    }

    function tick() {
        if (!running) return;
        ctx.clearRect(0, 0, width, height);
        for (const p of particles) {
            p.x += p.vx;
            p.y += p.vy;
            if (p.x < 0) p.x = width; if (p.x > width) p.x = 0;
            if (p.y < 0) p.y = height; if (p.y > height) p.y = 0;

            ctx.beginPath();
            ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
            ctx.fillStyle = p.color + p.alpha + ')';
            ctx.shadowBlur = 6;
            ctx.shadowColor = p.color + '0.8)';
            ctx.fill();
        }
        requestAnimationFrame(tick);
    }

    document.addEventListener('visibilitychange', () => {
        running = !document.hidden;
        if (running) requestAnimationFrame(tick);
    });

    window.addEventListener('resize', () => { resize(); createParticles(); });

    resize();
    createParticles();
    requestAnimationFrame(tick);
})();
