/**
 * Renders the Chart.js visualizations on the profile/statistics page using
 * the dataset injected by the server into window.CH_CHART_DATA.
 */
document.addEventListener('DOMContentLoaded', () => {
    if (!window.CH_CHART_DATA || typeof Chart === 'undefined') return;
    const data = window.CH_CHART_DATA;

    Chart.defaults.color = '#8b90b8';
    Chart.defaults.font.family = "'Rajdhani', sans-serif";

    // ---- Wins vs Losses doughnut ----
    const winLossEl = document.getElementById('winLossChart');
    if (winLossEl) {
        new Chart(winLossEl, {
            type: 'doughnut',
            data: {
                labels: ['Wins', 'Losses'],
                datasets: [{
                    data: [data.wins, data.losses],
                    backgroundColor: ['#34d399', '#f43f5e'],
                    borderColor: 'rgba(255,255,255,0.08)',
                    borderWidth: 2
                }]
            },
            options: {
                responsive: true,
                plugins: { legend: { position: 'bottom' } },
                cutout: '65%'
            }
        });
    }

    // ---- XP growth line chart ----
    const xpEl = document.getElementById('xpChart');
    if (xpEl) {
        new Chart(xpEl, {
            type: 'line',
            data: {
                labels: data.labels,
                datasets: [{
                    label: 'Cumulative XP',
                    data: data.xpTrajectory,
                    borderColor: '#a855f7',
                    backgroundColor: 'rgba(168,85,247,0.18)',
                    fill: true,
                    tension: 0.35,
                    pointBackgroundColor: '#22d3ee',
                    pointRadius: 3
                }]
            },
            options: {
                responsive: true,
                plugins: { legend: { display: false } },
                scales: {
                    x: { grid: { color: 'rgba(255,255,255,0.05)' } },
                    y: { grid: { color: 'rgba(255,255,255,0.05)' }, beginAtZero: true }
                }
            }
        });
    }
});
