// API Key Sentinel - Keys Management JS

// Fetch helper with CSRF token support
async function fetchWithCsrf(url, options = {}) {
    const xsrfToken = getCookie('XSRF-TOKEN');
    const headers = {
        'Content-Type': 'application/json',
        ...(xsrfToken ? { 'X-XSRF-TOKEN': xsrfToken } : {}),
        ...(options.headers || {})
    };

    return fetch(url, { ...options, headers });
}

// Check authentication and initialize user navbar profile
async function checkAuthAndInitNav() {
    try {
        const res = await fetch('/api/auth/me');
        if (!res.ok) {
            window.location.href = '/login.html';
            return null;
        }
        const user = await res.json();
        const userLabel = document.getElementById('navUsername');
        if (userLabel) {
            userLabel.innerText = user.fullName || user.username;
        }
        return user;
    } catch (err) {
        window.location.href = '/login.html';
        return null;
    }
}

// -------------------------------------------------------------
// KEYS LIST PAGE (keys.html)
// -------------------------------------------------------------
let currentKeys = [];
let deleteTargetId = null;

async function loadKeysList() {
    const query = document.getElementById('searchInput')?.value.trim() || '';
    const env = document.getElementById('filterEnv')?.value || '';
    const status = document.getElementById('filterStatus')?.value || '';
    const sort = document.getElementById('filterSort')?.value || 'expirationDate_asc';

    const [sortBy, sortDir] = sort.split('_');

    const params = new URLSearchParams();
    if (query) params.append('query', query);
    if (env) params.append('environment', env);
    if (status) params.append('status', status);
    if (sortBy) params.append('sortBy', sortBy);
    if (sortDir) params.append('sortDir', sortDir);

    const tableBody = document.getElementById('keysTableBody');
    if (!tableBody) return;

    tableBody.innerHTML = `
        <tr>
            <td colspan="8" class="text-center py-4 text-secondary">
                <div class="spinner-border spinner-border-sm text-primary me-2"></div>
                Loading API keys...
            </td>
        </tr>
    `;

    try {
        const response = await fetch(`/api/keys?${params.toString()}`);
        if (!response.ok) {
            if (response.status === 401) {
                window.location.href = '/login.html';
                return;
            }
            throw new Error('Failed to load API keys');
        }

        currentKeys = await response.json();
        renderKeysTable(currentKeys);
    } catch (err) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="8" class="text-center py-4 text-danger">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i> Failed to load API keys.
                </td>
            </tr>
        `;
    }
}

function renderKeysTable(keys) {
    const tableBody = document.getElementById('keysTableBody');
    const emptyState = document.getElementById('emptyState');
    const tableContainer = document.getElementById('tableContainer');

    if (!keys || keys.length === 0) {
        if (tableContainer) tableContainer.classList.add('d-none');
        if (emptyState) emptyState.classList.remove('d-none');
        return;
    }

    if (tableContainer) tableContainer.classList.remove('d-none');
    if (emptyState) emptyState.classList.add('d-none');

    tableBody.innerHTML = keys.map(k => {
        let envBadge = 'bg-secondary';
        if (k.environment === 'PRODUCTION') envBadge = 'bg-danger text-white';
        else if (k.environment === 'STAGING') envBadge = 'bg-warning text-dark';
        else if (k.environment === 'TESTING') envBadge = 'bg-info text-dark';
        else if (k.environment === 'DEVELOPMENT') envBadge = 'bg-primary text-white';

        let daysText = `${k.daysRemaining} days`;
        if (k.daysRemaining < 0) {
            daysText = `Expired ${Math.abs(k.daysRemaining)}d ago`;
        } else if (k.daysRemaining === 0) {
            daysText = `Expires today`;
        }

        return `
            <tr>
                <td class="align-middle fw-semibold text-white">
                    <a href="/key-details.html?id=${k.id}" class="text-decoration-none text-white hover-primary">
                        ${escapeHtml(k.apiName)}
                    </a>
                </td>
                <td class="align-middle text-secondary">${escapeHtml(k.providerName)}</td>
                <td class="align-middle font-monospace small text-info">${escapeHtml(k.maskedKey)}</td>
                <td class="align-middle">
                    <span class="badge ${envBadge}">${k.environment}</span>
                </td>
                <td class="align-middle text-secondary">${k.expirationDate}</td>
                <td class="align-middle">
                    <span class="fw-semibold ${k.daysRemaining <= 7 ? 'text-danger' : 'text-light'}">
                        ${daysText}
                    </span>
                </td>
                <td class="align-middle">
                    <span class="badge ${k.statusBadgeClass}">${formatStatus(k.status)}</span>
                </td>
                <td class="align-middle text-end">
                    <div class="btn-group btn-group-sm">
                        <button onclick="openRenewalModal(${k.id}, '${escapeHtml(k.apiName)}', '${k.expirationDate}')" class="btn btn-outline-success" title="Renew Key">
                            <i class="bi bi-arrow-repeat"></i>
                        </button>
                        <a href="/key-details.html?id=${k.id}" class="btn btn-outline-secondary" title="View Details">
                            <i class="bi bi-eye"></i>
                        </a>
                        <a href="/edit-key.html?id=${k.id}" class="btn btn-outline-primary" title="Edit">
                            <i class="bi bi-pencil"></i>
                        </a>
                        <button onclick="confirmDeleteKey(${k.id}, '${escapeHtml(k.apiName)}')" class="btn btn-outline-danger" title="Delete">
                            <i class="bi bi-trash"></i>
                        </button>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

function formatStatus(status) {
    switch (status) {
        case 'EXPIRING_SOON': return 'Expiring Soon';
        case 'WARNING': return 'Warning';
        case 'CRITICAL': return 'Critical';
        case 'EXPIRED': return 'Expired';
        case 'ACTIVE': return 'Active';
        default: return status;
    }
}

function escapeHtml(str) {
    if (!str) return '';
    return str.replace(/&/g, "&amp;")
              .replace(/</g, "&lt;")
              .replace(/>/g, "&gt;")
              .replace(/"/g, "&quot;")
              .replace(/'/g, "&#039;");
}

function confirmDeleteKey(id, name) {
    deleteTargetId = id;
    document.getElementById('deleteKeyName').innerText = name;
    const modal = new bootstrap.Modal(document.getElementById('deleteConfirmModal'));
    modal.show();
}

async function executeDeleteKey() {
    if (!deleteTargetId) return;
    const deleteBtn = document.getElementById('confirmDeleteBtn');
    deleteBtn.disabled = true;
    deleteBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Deleting...';

    try {
        const response = await fetchWithCsrf(`/api/keys/${deleteTargetId}`, {
            method: 'DELETE'
        });

        if (response.ok) {
            bootstrap.Modal.getInstance(document.getElementById('deleteConfirmModal')).hide();
            loadKeysList();
        } else {
            const err = await response.json();
            alert(err.message || 'Failed to delete key');
        }
    } catch (e) {
        alert('Network error while deleting key');
    } finally {
        deleteBtn.disabled = false;
        deleteBtn.innerHTML = 'Delete Key';
        deleteTargetId = null;
    }
}

// -------------------------------------------------------------
// ADD KEY PAGE (add-key.html)
// -------------------------------------------------------------
function previewKeyMasking() {
    const raw = document.getElementById('keyIdentifier').value.trim();
    const preview = document.getElementById('maskPreview');
    if (!preview) return;

    if (!raw) {
        preview.innerText = '••••';
        return;
    }

    if (raw.length <= 6) {
        preview.innerText = raw.charAt(0) + '••••' + raw.charAt(raw.length - 1);
        return;
    }

    let prefixEnd = 4;
    const dashIdx = raw.indexOf('-');
    const underIdx = raw.indexOf('_');
    if (dashIdx > 0 && dashIdx <= 8) prefixEnd = dashIdx + 1;
    else if (underIdx > 0 && underIdx <= 8) prefixEnd = underIdx + 1;

    const prefix = raw.substring(0, prefixEnd);
    const suffix = raw.substring(raw.length - 4);
    preview.innerText = `${prefix}••••••••${suffix}`;
}

async function handleAddKey(event) {
    event.preventDefault();
    const submitBtn = document.getElementById('saveKeyBtn');
    const alertBox = 'addKeyAlert';

    const apiName = document.getElementById('apiName').value.trim();
    const providerName = document.getElementById('providerName').value.trim();
    const keyIdentifier = document.getElementById('keyIdentifier').value.trim();
    const environment = document.getElementById('environment').value;
    const creationDate = document.getElementById('creationDate').value;
    const expirationDate = document.getElementById('expirationDate').value;
    const description = document.getElementById('description').value.trim();

    if (new Date(expirationDate) < new Date(creationDate)) {
        showAlert(alertBox, 'Expiration date cannot be earlier than Creation date', 'warning');
        return;
    }

    submitBtn.disabled = true;
    submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Saving Key...';

    try {
        const response = await fetchWithCsrf('/api/keys', {
            method: 'POST',
            body: JSON.stringify({
                apiName,
                providerName,
                keyIdentifier,
                environment,
                creationDate,
                expirationDate,
                description
            })
        });

        const data = await response.json();

        if (response.ok) {
            showAlert(alertBox, 'API Key added successfully! Redirecting...', 'success');
            setTimeout(() => {
                window.location.href = '/keys.html';
            }, 1000);
        } else {
            let msg = data.message || 'Failed to add API key';
            if (data.validationErrors) {
                msg = Object.values(data.validationErrors).join('<br>');
            }
            showAlert(alertBox, msg, 'danger');
        }
    } catch (err) {
        showAlert(alertBox, 'Connection error. Please try again.', 'danger');
    } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = '<i class="bi bi-check-lg me-1"></i> Save API Key';
    }
}

// -------------------------------------------------------------
// EDIT KEY PAGE (edit-key.html)
// -------------------------------------------------------------
async function loadKeyForEdit() {
    const params = new URLSearchParams(window.location.search);
    const id = params.get('id');
    if (!id) {
        window.location.href = '/keys.html';
        return;
    }

    try {
        const response = await fetch(`/api/keys/${id}`);
        if (!response.ok) {
            alert('Failed to load key details');
            window.location.href = '/keys.html';
            return;
        }

        const key = await response.json();

        document.getElementById('keyId').value = key.id;
        document.getElementById('apiName').value = key.apiName;
        document.getElementById('providerName').value = key.providerName;
        document.getElementById('keyIdentifier').value = key.maskedKey;
        document.getElementById('environment').value = key.environment;
        document.getElementById('creationDate').value = key.creationDate;
        document.getElementById('expirationDate').value = key.expirationDate;
        document.getElementById('description').value = key.description || '';

        previewKeyMasking();
    } catch (err) {
        alert('Error loading key');
        window.location.href = '/keys.html';
    }
}

async function handleUpdateKey(event) {
    event.preventDefault();
    const id = document.getElementById('keyId').value;
    const submitBtn = document.getElementById('updateKeyBtn');
    const alertBox = 'editKeyAlert';

    const apiName = document.getElementById('apiName').value.trim();
    const providerName = document.getElementById('providerName').value.trim();
    const keyIdentifier = document.getElementById('keyIdentifier').value.trim();
    const environment = document.getElementById('environment').value;
    const creationDate = document.getElementById('creationDate').value;
    const expirationDate = document.getElementById('expirationDate').value;
    const description = document.getElementById('description').value.trim();

    if (new Date(expirationDate) < new Date(creationDate)) {
        showAlert(alertBox, 'Expiration date cannot be earlier than Creation date', 'warning');
        return;
    }

    submitBtn.disabled = true;
    submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Updating...';

    try {
        const response = await fetchWithCsrf(`/api/keys/${id}`, {
            method: 'PUT',
            body: JSON.stringify({
                apiName,
                providerName,
                keyIdentifier,
                environment,
                creationDate,
                expirationDate,
                description
            })
        });

        const data = await response.json();

        if (response.ok) {
            showAlert(alertBox, 'API Key updated successfully! Redirecting...', 'success');
            setTimeout(() => {
                window.location.href = `/key-details.html?id=${id}`;
            }, 1000);
        } else {
            let msg = data.message || 'Failed to update key';
            if (data.validationErrors) {
                msg = Object.values(data.validationErrors).join('<br>');
            }
            showAlert(alertBox, msg, 'danger');
        }
    } catch (err) {
        showAlert(alertBox, 'Connection error. Please try again.', 'danger');
    } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = '<i class="bi bi-check-lg me-1"></i> Update API Key';
    }
}

// -------------------------------------------------------------
// KEY DETAILS PAGE (key-details.html)
// -------------------------------------------------------------
async function loadKeyDetails() {
    const params = new URLSearchParams(window.location.search);
    const id = params.get('id');
    if (!id) {
        window.location.href = '/keys.html';
        return;
    }

    try {
        const response = await fetch(`/api/keys/${id}`);
        if (!response.ok) {
            alert('Failed to load key details');
            window.location.href = '/keys.html';
            return;
        }

        const key = await response.json();

        document.getElementById('detailApiName').innerText = key.apiName;
        document.getElementById('detailProvider').innerText = key.providerName;
        document.getElementById('detailMaskedKey').innerText = key.maskedKey;
        document.getElementById('detailEnvironment').innerText = key.environment;
        document.getElementById('detailCreationDate').innerText = key.creationDate;
        document.getElementById('detailExpirationDate').innerText = key.expirationDate;
        document.getElementById('detailDaysRemaining').innerText = `${key.daysRemaining} days`;
        document.getElementById('detailDescription').innerText = key.description || 'No description provided';
        document.getElementById('detailStatusBadge').innerText = formatStatus(key.status);
        document.getElementById('detailStatusBadge').className = `badge ${key.statusBadgeClass} fs-6 px-3 py-2`;

        // Update Edit button link
        document.getElementById('detailEditLink').href = `/edit-key.html?id=${key.id}`;
        // Set delete and renew actions
        document.getElementById('detailDeleteBtn').onclick = () => confirmDeleteKey(key.id, key.apiName);
        const renewBtn = document.getElementById('detailRenewBtn');
        if (renewBtn) {
            renewBtn.onclick = () => openRenewalModal(key.id, key.apiName, key.expirationDate);
        }

    } catch (err) {
        alert('Error loading key');
        window.location.href = '/keys.html';
    }
}

