// API Key Sentinel - Renewal Management JS

let activeRenewalKeyId = null;

function openRenewalModal(keyId, apiName, currentExpiry) {
    activeRenewalKeyId = keyId;
    document.getElementById('renewalKeyId').value = keyId;
    document.getElementById('renewalKeyName').innerText = apiName;
    document.getElementById('renewalPreviousExpiry').innerText = currentExpiry;

    // Minimum new expiration date must be tomorrow
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    const minDateStr = tomorrow.toISOString().split('T')[0];

    // Default suggested expiration date = 1 year from previous expiry (or today + 1 year)
    const baseDate = new Date(currentExpiry);
    const suggestedYear = isNaN(baseDate.getTime()) ? tomorrow : baseDate;
    suggestedYear.setFullYear(suggestedYear.getFullYear() + 1);
    const defaultDateStr = suggestedYear.toISOString().split('T')[0];

    const input = document.getElementById('renewalNewExpirationDate');
    input.min = minDateStr;
    input.value = defaultDateStr;

    document.getElementById('renewalNotes').value = '';
    document.getElementById('renewalNewKeyIdentifier').value = '';

    const modal = new bootstrap.Modal(document.getElementById('renewalModal'));
    modal.show();
}

async function handleRenewalSubmit(event) {
    event.preventDefault();
    if (!activeRenewalKeyId) return;

    const btn = document.getElementById('submitRenewalBtn');
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Renewing...';

    const newExpirationDate = document.getElementById('renewalNewExpirationDate').value;
    const newKeyIdentifier = document.getElementById('renewalNewKeyIdentifier').value.trim();
    const notes = document.getElementById('renewalNotes').value.trim();

    try {
        const response = await fetchWithCsrf(`/api/keys/${activeRenewalKeyId}/renew`, {
            method: 'POST',
            body: JSON.stringify({
                newExpirationDate,
                newKeyIdentifier: newKeyIdentifier || null,
                notes: notes || null
            })
        });

        const data = await response.json();

        if (response.ok) {
            bootstrap.Modal.getInstance(document.getElementById('renewalModal')).hide();
            alert(`Key '${data.apiName}' successfully renewed! New expiration: ${data.expirationDate} (${data.daysRemaining} days remaining). A new notification cycle has begun.`);
            
            // Reload table or page if applicable
            if (typeof loadKeysList === 'function') {
                loadKeysList();
            } else if (typeof loadKeyDetails === 'function') {
                loadKeyDetails();
            } else if (typeof loadDashboard === 'function') {
                loadDashboard();
            }
        } else {
            alert(data.message || 'Renewal failed');
        }
    } catch (err) {
        alert('Network error while processing renewal');
    } finally {
        btn.disabled = false;
        btn.innerHTML = '<i class="bi bi-arrow-repeat me-1"></i> Confirm Renewal';
    }
}

// -------------------------------------------------------------
// RENEWAL HISTORY AUDIT PAGE (renewal-history.html)
// -------------------------------------------------------------
async function loadAllRenewals() {
    const tableBody = document.getElementById('renewalsTableBody');
    const emptyState = document.getElementById('emptyRenewalState');
    const tableContainer = document.getElementById('renewalTableContainer');

    if (!tableBody) return;

    tableBody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center py-4 text-secondary">
                <div class="spinner-border spinner-border-sm text-primary me-2"></div>
                Loading renewal audit records...
            </td>
        </tr>
    `;

    try {
        const response = await fetch('/api/keys/renewals/all');
        if (!response.ok) {
            if (response.status === 401) {
                window.location.href = '/login.html';
                return;
            }
            throw new Error('Failed to load renewals');
        }

        const renewals = await response.json();

        if (!renewals || renewals.length === 0) {
            if (tableContainer) tableContainer.classList.add('d-none');
            if (emptyState) emptyState.classList.remove('d-none');
            return;
        }

        if (tableContainer) tableContainer.classList.remove('d-none');
        if (emptyState) emptyState.classList.add('d-none');

        tableBody.innerHTML = renewals.map(r => {
            const renewalFormattedDate = new Date(r.renewalDate).toLocaleString();

            return `
                <tr>
                    <td class="align-middle fw-semibold text-white">
                        <a href="/key-details.html?id=${r.apiKeyId}" class="text-white text-decoration-none hover-primary">
                            ${escapeHtml(r.apiName)}
                        </a>
                    </td>
                    <td class="align-middle text-secondary">${escapeHtml(r.providerName)}</td>
                    <td class="align-middle text-danger font-monospace small">${r.previousExpirationDate}</td>
                    <td class="align-middle text-success font-monospace fw-bold">${r.newExpirationDate}</td>
                    <td class="align-middle text-info">${escapeHtml(r.renewedByFullName || r.renewedByUsername)}</td>
                    <td class="align-middle text-secondary small">${renewalFormattedDate}</td>
                    <td class="align-middle text-light small">${escapeHtml(r.notes || '—')}</td>
                </tr>
            `;
        }).join('');
    } catch (err) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="7" class="text-center py-4 text-danger">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i> Failed to load renewal audit logs.
                </td>
            </tr>
        `;
    }
}

