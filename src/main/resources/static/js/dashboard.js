// API Key Sentinel - Dashboard JS

async function loadDashboard() {
    try {
        const response = await fetch('/api/dashboard');
        if (!response.ok) {
            if (response.status === 401) {
                window.location.href = '/login.html';
                return;
            }
            throw new Error('Failed to load dashboard summary');
        }

        const data = await response.json();
        renderSummaryCards(data);
        renderUrgencyAlert(data);
        renderUpcomingKeys(data.upcomingExpiringKeys);
        renderProviderDistribution(data.providerDistribution, data.totalKeys);
        renderRecentNotifications(data.recentNotifications);
    } catch (err) {
        console.error('Dashboard loading error:', err);
    }
}

function renderSummaryCards(data) {
    document.getElementById('statTotalKeys').innerText = data.totalKeys;
    document.getElementById('statActiveKeys').innerText = data.activeKeys;
    document.getElementById('statExpiringSoonKeys').innerText = data.expiringSoonKeys;
    document.getElementById('statCriticalKeys').innerText = data.criticalKeys;
    document.getElementById('statExpiredKeys').innerText = data.expiredKeys;
}

function renderUrgencyAlert(data) {
    const alertBox = document.getElementById('urgencyAlertBox');
    if (!alertBox) return;

    if (data.criticalKeys > 0) {
        alertBox.className = 'alert alert-danger d-flex align-items-center mb-4';
        alertBox.innerHTML = `
            <i class="bi bi-exclamation-octagon-fill fs-3 me-3"></i>
            <div>
                <strong class="d-block">CRITICAL EXPIRATION WARNING</strong>
                You have <strong>${data.criticalKeys}</strong> API key(s) expiring within 1 to 3 days! Take action now to prevent service disruptions.
            </div>
            <a href="/keys.html?status=CRITICAL" class="btn btn-sm btn-danger ms-auto fw-semibold">View Critical Keys</a>
        `;
        alertBox.classList.remove('d-none');
    } else if (data.warningKeys > 0) {
        alertBox.className = 'alert alert-warning d-flex align-items-center mb-4 text-dark';
        alertBox.innerHTML = `
            <i class="bi bi-exclamation-triangle-fill fs-3 me-3"></i>
            <div>
                <strong class="d-block">Upcoming Expirations</strong>
                You have <strong>${data.warningKeys}</strong> API key(s) in Warning status (4 to 7 days remaining).
            </div>
            <a href="/keys.html?status=WARNING" class="btn btn-sm btn-warning text-dark ms-auto fw-semibold">Review Keys</a>
        `;
        alertBox.classList.remove('d-none');
    } else {
        alertBox.classList.add('d-none');
    }
}

function renderUpcomingKeys(upcomingKeys) {
    const container = document.getElementById('upcomingKeysContainer');
    if (!container) return;

    if (!upcomingKeys || upcomingKeys.length === 0) {
        container.innerHTML = `
            <div class="text-center py-4 text-secondary">
                <i class="bi bi-check2-circle fs-2 text-success mb-2 d-block"></i>
                <p class="mb-0">All API keys are active. No keys expiring in the next 30 days.</p>
            </div>
        `;
        return;
    }

    container.innerHTML = upcomingKeys.map(k => {
        let badgeColor = 'bg-info text-dark';
        if (k.status === 'CRITICAL') badgeColor = 'bg-danger text-white';
        else if (k.status === 'WARNING') badgeColor = 'bg-warning text-dark';

        return `
            <div class="p-3 mb-2 rounded bg-dark border border-secondary d-flex justify-content-between align-items-center">
                <div>
                    <a href="/key-details.html?id=${k.id}" class="fw-bold text-white text-decoration-none hover-primary">
                        ${escapeHtml(k.apiName)}
                    </a>
                    <div class="small text-secondary mt-1">
                        <span class="me-2"><i class="bi bi-building me-1"></i>${escapeHtml(k.providerName)}</span>
                        <span><i class="bi bi-calendar-event me-1"></i>Expires: ${k.expirationDate}</span>
                    </div>
                </div>
                <div class="text-end">
                    <span class="badge ${badgeColor} mb-1 d-block">${k.daysRemaining} days left</span>
                    <a href="/key-details.html?id=${k.id}" class="btn btn-sm btn-outline-primary py-0 px-2" style="font-size: 0.75rem;">
                        View
                    </a>
                </div>
            </div>
        `;
    }).join('');
}

function renderProviderDistribution(providers, totalKeys) {
    const container = document.getElementById('providerDistContainer');
    if (!container) return;

    if (!providers || Object.keys(providers).length === 0) {
        container.innerHTML = `<p class="text-secondary small mb-0 text-center py-3">No provider data available.</p>`;
        return;
    }

    const colors = ['bg-primary', 'bg-info', 'bg-warning', 'bg-success', 'bg-danger', 'bg-secondary'];
    let idx = 0;

    let html = '';
    for (const [provider, count] of Object.entries(providers)) {
        const percent = totalKeys > 0 ? Math.round((count / totalKeys) * 100) : 0;
        const color = colors[idx % colors.length];
        idx++;

        html += `
            <div class="mb-3">
                <div class="d-flex justify-content-between small mb-1">
                    <span class="text-white fw-semibold">${escapeHtml(provider)}</span>
                    <span class="text-secondary">${count} key(s) (${percent}%)</span>
                </div>
                <div class="progress" style="height: 8px; background-color: #1e293b;">
                    <div class="progress-bar ${color}" role="progressbar" style="width: ${percent}%;"></div>
                </div>
            </div>
        `;
    }

    container.innerHTML = html;
}

function renderRecentNotifications(notifications) {
    const container = document.getElementById('recentNotificationsContainer');
    if (!container) return;

    if (!notifications || notifications.length === 0) {
        container.innerHTML = `<p class="text-secondary small mb-0 text-center py-3">No recent notifications logged.</p>`;
        return;
    }

    container.innerHTML = notifications.map(n => {
        const isSent = n.status === 'SENT';
        const icon = isSent 
            ? '<i class="bi bi-check-circle-fill text-success fs-5 me-2"></i>'
            : '<i class="bi bi-exclamation-circle-fill text-danger fs-5 me-2"></i>';

        const timeStr = new Date(n.sentAt).toLocaleDateString() + ' ' + new Date(n.sentAt).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'});

        return `
            <div class="p-2 mb-2 rounded bg-dark border border-secondary d-flex align-items-center justify-content-between">
                <div class="d-flex align-items-center">
                    ${icon}
                    <div>
                        <span class="text-white small fw-semibold d-block">${escapeHtml(n.apiName)} (${escapeHtml(n.providerName)})</span>
                        <span class="text-secondary" style="font-size: 0.75rem;">Notice: ${escapeHtml(n.notificationType)}</span>
                    </div>
                </div>
                <span class="text-secondary" style="font-size: 0.75rem;">${timeStr}</span>
            </div>
        `;
    }).join('');
}

