// API Key Sentinel - Authentication JS

function getCookie(name) {
    const value = `; ${document.cookie}`;
    const parts = value.split(`; ${name}=`);
    if (parts.length === 2) return parts.pop().split(';').shift();
    return null;
}

function showAlert(containerId, message, type = 'danger') {
    const container = document.getElementById(containerId);
    if (!container) return;

    container.innerHTML = `
        <div class="alert alert-${type} alert-dismissible fade show" role="alert">
            <i class="bi bi-info-circle-fill me-2"></i> ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    `;
}

// User Registration Handler
async function handleRegister(event) {
    event.preventDefault();
    const alertBox = 'registerAlert';
    const submitBtn = document.getElementById('registerBtn');

    const fullName = document.getElementById('fullName').value.trim();
    const username = document.getElementById('username').value.trim();
    const email = document.getElementById('email').value.trim();
    const password = document.getElementById('password').value;
    const confirmPassword = document.getElementById('confirmPassword').value;
    const role = document.getElementById('role').value;

    if (password !== confirmPassword) {
        showAlert(alertBox, 'Passwords do not match. Please verify.', 'warning');
        return;
    }

    if (password.length < 6) {
        showAlert(alertBox, 'Password must be at least 6 characters long.', 'warning');
        return;
    }

    submitBtn.disabled = true;
    submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Creating Account...';

    try {
        const response = await fetch('/api/auth/register', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ fullName, username, email, password, role })
        });

        const data = await response.json();

        if (response.ok && data.success) {
            showAlert(alertBox, data.message + ' Redirecting to login...', 'success');
            setTimeout(() => {
                window.location.href = '/login.html?registered=true';
            }, 1500);
        } else {
            let msg = data.message || 'Registration failed';
            if (data.validationErrors) {
                msg = Object.values(data.validationErrors).join('<br>');
            }
            showAlert(alertBox, msg, 'danger');
        }
    } catch (err) {
        showAlert(alertBox, 'Connection error. Please ensure the server is running.', 'danger');
    } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = 'Register';
    }
}

// User Login Handler
async function handleLogin(event) {
    event.preventDefault();
    const alertBox = 'loginAlert';
    const submitBtn = document.getElementById('loginBtn');

    const usernameOrEmail = document.getElementById('usernameOrEmail').value.trim();
    const password = document.getElementById('password').value;

    submitBtn.disabled = true;
    submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Authenticating...';

    try {
        const response = await fetch('/api/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ usernameOrEmail, password })
        });

        const data = await response.json();

        if (response.ok && data.success) {
            // Save basic user info for top navigation display
            localStorage.setItem('sentinel_user', JSON.stringify({
                userId: data.userId,
                username: data.username,
                fullName: data.fullName,
                email: data.email,
                role: data.role
            }));

            showAlert(alertBox, 'Login successful! Redirecting to dashboard...', 'success');
            setTimeout(() => {
                window.location.href = '/dashboard.html';
            }, 800);
        } else {
            showAlert(alertBox, data.message || 'Invalid username or password', 'danger');
        }
    } catch (err) {
        showAlert(alertBox, 'Connection error. Please try again.', 'danger');
    } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = 'Sign In';
    }
}

// User Logout Handler
async function handleLogout() {
    try {
        const xsrfToken = getCookie('XSRF-TOKEN');
        await fetch('/api/auth/logout', {
            method: 'POST',
            headers: {
                ...(xsrfToken ? { 'X-XSRF-TOKEN': xsrfToken } : {})
            }
        });
    } catch (err) {
        console.error('Logout error:', err);
    } finally {
        localStorage.removeItem('sentinel_user');
        window.location.href = '/login.html?loggedOut=true';
    }
}

