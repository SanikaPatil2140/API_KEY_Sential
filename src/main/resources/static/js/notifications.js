// API Key Sentinel - Notifications & Preferences JS

// -------------------------------------------------------------
// NOTIFICATION HISTORY (notifications.html)
// -------------------------------------------------------------
let allHistories = [];

async function loadNotificationHistory() {
    const tableBody = document.getElementById('historyTableBody');
    const emptyState = document.getElementById('emptyHistoryState');
    const tableContainer = document.getElementById('historyTableContainer');

    if (!tableBody) return;

    tableBody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center py-4 text-secondary">
                <div class="spinner-border spinner-border-sm text-primary me-2"></div>
                Loading notification logs...
            </td>
        </tr>
    `;

    try {
        const response = await fetch('/api/notifications');
        if (!response.ok) {
            if (response.status === 401) {
                window.location.href = '/login.html';
                return;
            }
            throw new Error('Failed to load history');
        }

        allHistories = await response.json();
        renderHistoryTable(allHistories);
    } catch (err) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="7" class="text-center py-4 text-danger">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i> Failed to load notification logs.
                </td>
            </tr>
        `;
    }
}

function renderHistoryTable(histories) {
    const tableBody = document.getElementById('historyTableBody');
    const emptyState = document.getElementById('emptyHistoryState');
    const tableContainer = document.getElementById('historyTableContainer');
    const filterStatus = document.getElementById('filterHistoryStatus')?.value || '';

    let filtered = histories;
    if (filterStatus) {
        filtered = histories.filter(h => h.status === filterStatus);
    }

    if (!filtered || filtered.length === 0) {
        if (tableContainer) tableContainer.classList.add('d-none');
        if (emptyState) emptyState.classList.remove('d-none');
        return;
    }

    if (tableContainer) tableContainer.classList.remove('d-none');
    if (emptyState) emptyState.classList.add('d-none');

    tableBody.innerHTML = filtered.map(h => {
        const isSent = h.status === 'SENT';
        const statusBadge = isSent 
            ? '<span class="badge bg-success"><i class="bi bi-check-circle-fill me-1"></i> SENT</span>'
            : `<span class="badge bg-danger" title="${escapeHtml(h.errorMessage || 'Delivery failed')}"><i class="bi bi-x-circle-fill me-1"></i> FAILED</span>`;

        const formattedDate = new Date(h.sentAt).toLocaleString();

        return `
            <tr>
                <td class="align-middle fw-semibold text-white">
                    <a href="/key-details.html?id=${h.apiKeyId}" class="text-decoration-none text-white hover-primary">
                        ${escapeHtml(h.apiName)}
                    </a>
                </td>
                <td class="align-middle text-secondary">${escapeHtml(h.providerName)}</td>
                <td class="align-middle text-info small">${escapeHtml(h.recipientEmail)}</td>
                <td class="align-middle">
                    <span class="badge bg-secondary font-monospace">${escapeHtml(h.notificationTypeDisplay)}</span>
                </td>
                <td class="align-middle text-secondary">${h.targetExpirationDate}</td>
                <td class="align-middle">${statusBadge}</td>
                <td class="align-middle text-secondary small">${formattedDate}</td>
            </tr>
        `;
    }).join('');
}

async function triggerTestEmail() {
    const btn = document.getElementById('testEmailBtn');
    if (btn) {
        btn.disabled = true;
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Sending...';
    }

    try {
        const res = await fetchWithCsrf('/api/notifications/test-email', { method: 'POST' });
        const data = await res.json();
        if (data.success) {
            alert('Success: ' + data.message);
        } else {
            alert('Notice: ' + data.message + '\n\nNote: If SMTP is not yet configured, set SMTP_USERNAME and SMTP_PASSWORD environment variables.');
        }
        loadNotificationHistory();
    } catch (e) {
        alert('Error triggering test email');
    } finally {
        if (btn) {
            btn.disabled = false;
            btn.innerHTML = '<i class="bi bi-send me-1"></i> Send Test Alert';
        }
    }
}

// -------------------------------------------------------------
// NOTIFICATION PREFERENCES (preferences.html)
// -------------------------------------------------------------
async function loadPreferences() {
    try {
        const response = await fetch('/api/notifications/preferences');
        if (!response.ok) {
            if (response.status === 401) {
                window.location.href = '/login.html';
                return;
            }
            throw new Error('Failed to load preferences');
        }

        const pref = await response.json();

        document.getElementById('emailChannel').checked = pref.emailChannel;
        document.getElementById('notify30Days').checked = pref.notify30Days;
        document.getElementById('notify15Days').checked = pref.notify15Days;
        document.getElementById('notify7Days').checked = pref.notify7Days;
        document.getElementById('notify3Days').checked = pref.notify3Days;
        document.getElementById('notify1Day').checked = pref.notify1Day;
        document.getElementById('notifyOnExpiry').checked = pref.notifyOnExpiry;

        if (pref.updatedAt) {
            document.getElementById('prefLastUpdated').innerText = new Date(pref.updatedAt).toLocaleString();
        }
    } catch (err) {
        showAlert('prefAlert', 'Failed to load preferences from server', 'danger');
    }
}

async function handleSavePreferences(event) {
    event.preventDefault();
    const btn = document.getElementById('savePrefBtn');
    const alertBox = 'prefAlert';

    btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Saving...';

    const payload = {
        emailChannel: document.getElementById('emailChannel').checked,
        notify30Days: document.getElementById('notify30Days').checked,
        notify15Days: document.getElementById('notify15Days').checked,
        notify7Days: document.getElementById('notify7Days').checked,
        notify3Days: document.getElementById('notify3Days').checked,
        notify1Day: document.getElementById('notify1Day').checked,
        notifyOnExpiry: document.getElementById('notifyOnExpiry').checked
    };

    try {
        const response = await fetchWithCsrf('/api/notifications/preferences', {
            method: 'PUT',
            body: JSON.stringify(payload)
        });

        const data = await response.json();
        if (response.ok) {
            showAlert(alertBox, 'Reminder preferences updated successfully!', 'success');
            if (data.updatedAt) {
                document.getElementById('prefLastUpdated').innerText = new Date(data.updatedAt).toLocaleString();
            }
        } else {
            showAlert(alertBox, data.message || 'Failed to update preferences', 'danger');
        }
    } catch (err) {
        showAlert(alertBox, 'Network error while saving preferences', 'danger');
    } finally {
        btn.disabled = false;
        btn.innerHTML = '<i class="bi bi-check-lg me-1"></i> Save Preferences';
    }
}

