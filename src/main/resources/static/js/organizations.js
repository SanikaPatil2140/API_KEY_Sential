// API Key Sentinel - Organizations JS

let currentOrgs = [];
let selectedOrgId = null;
let currentOrgData = null;

async function loadOrganizations() {
    const listContainer = document.getElementById('orgListContainer');
    const noOrgsCard = document.getElementById('noOrgsCard');
    const dashboardSection = document.getElementById('orgDashboardSection');

    try {
        const response = await fetch('/api/organizations');
        if (!response.ok) {
            if (response.status === 401) {
                window.location.href = '/login.html';
                return;
            }
            throw new Error('Failed to load organizations');
        }

        currentOrgs = await response.json();

        if (!currentOrgs || currentOrgs.length === 0) {
            if (listContainer) listContainer.innerHTML = '<p class="text-secondary small text-center py-3">No organizations yet.</p>';
            if (noOrgsCard) noOrgsCard.classList.remove('d-none');
            if (dashboardSection) dashboardSection.classList.add('d-none');
            return;
        }

        if (noOrgsCard) noOrgsCard.classList.add('d-none');
        if (dashboardSection) dashboardSection.classList.remove('d-none');

        // Render Org list items
        listContainer.innerHTML = currentOrgs.map(org => {
            const isActive = org.id === selectedOrgId;
            return `
                <button type="button" onclick="selectOrganization(${org.id})" 
                        class="list-group-item list-group-item-action bg-dark text-light border-secondary p-3 ${isActive ? 'active border-primary' : ''}">
                    <div class="d-flex justify-content-between align-items-start">
                        <strong class="text-white">${escapeHtml(org.name)}</strong>
                        <span class="badge ${org.currentUserRole === 'ADMIN' ? 'bg-danger' : 'bg-primary'}">${org.currentUserRole}</span>
                    </div>
                    <div class="small text-secondary mt-1">
                        <span><i class="bi bi-people me-1"></i>${org.memberCount} member(s)</span> •
                        <span><i class="bi bi-key me-1"></i>${org.keyCount} key(s)</span>
                    </div>
                </button>
            `;
        }).join('');

        // Select the first organization if none selected
        if (!selectedOrgId && currentOrgs.length > 0) {
            selectOrganization(currentOrgs[0].id);
        }
    } catch (err) {
        console.error('Organizations loading error:', err);
    }
}

async function selectOrganization(orgId) {
    selectedOrgId = orgId;
    loadOrganizations(); // update active highlight

    const loadingSpinner = document.getElementById('orgLoadingSpinner');
    const contentArea = document.getElementById('orgContentArea');
    if (loadingSpinner) loadingSpinner.classList.remove('d-none');
    if (contentArea) contentArea.classList.add('d-none');

    try {
        const response = await fetch(`/api/organizations/${orgId}/dashboard`);
        if (!response.ok) {
            alert('Failed to load organization dashboard');
            return;
        }

        currentOrgData = await response.json();
        renderOrgDashboard(currentOrgData);
    } catch (err) {
        alert('Error loading organization details');
    } finally {
        if (loadingSpinner) loadingSpinner.classList.add('d-none');
        if (contentArea) contentArea.classList.remove('d-none');
    }
}

function renderOrgDashboard(data) {
    document.getElementById('orgTitle').innerText = data.organizationName;
    document.getElementById('orgDescription').innerText = data.description || 'No description provided';
    
    const roleBadge = document.getElementById('orgUserRoleBadge');
    roleBadge.innerText = data.currentUserRole;
    roleBadge.className = `badge ${data.currentUserRole === 'ADMIN' ? 'bg-danger' : 'bg-primary'} fs-6 px-3 py-2`;

    // Show/hide Admin only controls
    const isAdmin = data.currentUserRole === 'ADMIN';
    const addMemberBtn = document.getElementById('openAddMemberModalBtn');
    if (addMemberBtn) {
        addMemberBtn.style.display = isAdmin ? 'inline-flex' : 'none';
    }

    // Metrics
    document.getElementById('orgStatTotalKeys').innerText = data.totalKeys;
    document.getElementById('orgStatActiveKeys').innerText = data.activeKeys;
    document.getElementById('orgStatExpiringKeys').innerText = data.expiringSoonKeys;
    document.getElementById('orgStatCriticalKeys').innerText = data.criticalKeys;
    document.getElementById('orgStatExpiredKeys').innerText = data.expiredKeys;

    // Keys Table
    renderOrgKeysTable(data.keys);

    // Members Table
    renderOrgMembersTable(data.members, isAdmin);
}

function renderOrgKeysTable(keys) {
    const tableBody = document.getElementById('orgKeysTableBody');
    if (!tableBody) return;

    if (!keys || keys.length === 0) {
        tableBody.innerHTML = `<tr><td colspan="7" class="text-center py-4 text-secondary">No API keys assigned to this organization.</td></tr>`;
        return;
    }

    tableBody.innerHTML = keys.map(k => {
        let envBadge = 'bg-secondary';
        if (k.environment === 'PRODUCTION') envBadge = 'bg-danger text-white';
        else if (k.environment === 'STAGING') envBadge = 'bg-warning text-dark';
        else if (k.environment === 'TESTING') envBadge = 'bg-info text-dark';
        else if (k.environment === 'DEVELOPMENT') envBadge = 'bg-primary text-white';

        return `
            <tr>
                <td class="align-middle fw-semibold text-white">
                    <a href="/key-details.html?id=${k.id}" class="text-white text-decoration-none hover-primary">
                        ${escapeHtml(k.apiName)}
                    </a>
                </td>
                <td class="align-middle text-secondary">${escapeHtml(k.providerName)}</td>
                <td class="align-middle font-monospace small text-info">${escapeHtml(k.maskedKey)}</td>
                <td class="align-middle"><span class="badge ${envBadge}">${k.environment}</span></td>
                <td class="align-middle text-secondary">${k.expirationDate}</td>
                <td class="align-middle"><span class="badge ${k.statusBadgeClass}">${k.daysRemaining}d (${formatStatus(k.status)})</span></td>
                <td class="align-middle text-end">
                    <button onclick="openRenewalModal(${k.id}, '${escapeHtml(k.apiName)}', '${k.expirationDate}')" class="btn btn-outline-success btn-sm" title="Renew Key">
                        <i class="bi bi-arrow-repeat"></i>
                    </button>
                    <a href="/key-details.html?id=${k.id}" class="btn btn-outline-secondary btn-sm" title="View Details">
                        <i class="bi bi-eye"></i>
                    </a>
                </td>
            </tr>
        `;
    }).join('');
}

function renderOrgMembersTable(members, isAdmin) {
    const tableBody = document.getElementById('orgMembersTableBody');
    if (!tableBody) return;

    if (!members || members.length === 0) {
        tableBody.innerHTML = `<tr><td colspan="5" class="text-center py-4 text-secondary">No members found.</td></tr>`;
        return;
    }

    tableBody.innerHTML = members.map(m => {
        const isSelf = localStorage.getItem('sentinel_user') && JSON.parse(localStorage.getItem('sentinel_user')).userId === m.userId;
        const removeBtn = (isAdmin && !isSelf) 
            ? `<button onclick="handleRemoveMember(${m.userId}, '${escapeHtml(m.fullName || m.username)}')" class="btn btn-outline-danger btn-sm py-0 px-2" title="Remove Member">
                   <i class="bi bi-person-x"></i>
               </button>`
            : '—';

        return `
            <tr>
                <td class="align-middle fw-semibold text-white">
                    ${escapeHtml(m.fullName || m.username)} ${isSelf ? '<span class="badge bg-secondary ms-1">You</span>' : ''}
                </td>
                <td class="align-middle text-secondary">${escapeHtml(m.email)}</td>
                <td class="align-middle">
                    <span class="badge ${m.role === 'ADMIN' ? 'bg-danger' : 'bg-primary'}">${m.role}</span>
                </td>
                <td class="align-middle"><span class="badge bg-success">${m.status}</span></td>
                <td class="align-middle text-end">${removeBtn}</td>
            </tr>
        `;
    }).join('');
}

async function handleCreateOrganization(event) {
    event.preventDefault();
    const btn = document.getElementById('createOrgBtn');
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Creating...';

    const name = document.getElementById('newOrgName').value.trim();
    const description = document.getElementById('newOrgDescription').value.trim();

    try {
        const response = await fetchWithCsrf('/api/organizations', {
            method: 'POST',
            body: JSON.stringify({ name, description })
        });

        const data = await response.json();
        if (response.ok) {
            bootstrap.Modal.getInstance(document.getElementById('createOrgModal')).hide();
            selectedOrgId = data.id;
            await loadOrganizations();
            alert(`Organization '${data.name}' created successfully!`);
        } else {
            alert(data.message || 'Failed to create organization');
        }
    } catch (e) {
        alert('Network error while creating organization');
    } finally {
        btn.disabled = false;
        btn.innerHTML = 'Create Organization';
    }
}

async function handleAddMember(event) {
    event.preventDefault();
    if (!selectedOrgId) return;

    const btn = document.getElementById('submitAddMemberBtn');
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Adding...';

    const usernameOrEmail = document.getElementById('memberIdentifier').value.trim();
    const role = document.getElementById('memberRole').value;

    try {
        const response = await fetchWithCsrf(`/api/organizations/${selectedOrgId}/members`, {
            method: 'POST',
            body: JSON.stringify({ usernameOrEmail, role })
        });

        const data = await response.json();
        if (response.ok) {
            bootstrap.Modal.getInstance(document.getElementById('addMemberModal')).hide();
            selectOrganization(selectedOrgId);
            alert(`User '${data.fullName || data.username}' added as ${data.role}!`);
        } else {
            alert(data.message || 'Failed to add member');
        }
    } catch (e) {
        alert('Network error while adding member');
    } finally {
        btn.disabled = false;
        btn.innerHTML = 'Add Member';
    }
}

async function handleRemoveMember(userId, name) {
    if (!selectedOrgId) return;
    if (!confirm(`Are you sure you want to remove '${name}' from this organization?`)) return;

    try {
        const response = await fetchWithCsrf(`/api/organizations/${selectedOrgId}/members/${userId}`, {
            method: 'DELETE'
        });

        if (response.ok) {
            selectOrganization(selectedOrgId);
        } else {
            const err = await response.json();
            alert(err.message || 'Failed to remove member');
        }
    } catch (e) {
        alert('Network error while removing member');
    }
}

