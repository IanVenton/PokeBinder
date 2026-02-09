// src/UsersAndBinders/renderSetUsernamePrompt.ts
import { apiCall, API } from '../config/api';
import { checkAuth } from '../auth/authService';

export function renderSetUsernamePrompt() {
    const app = document.querySelector<HTMLDivElement>('#app')!;
    app.innerHTML = `
        <div class="set-username">
            <h2>Set Your Username</h2>
            <p>Choose a username for your account (max 16 characters)</p>
            <input id="usernameInput" type="text" placeholder="Username" maxlength="16" />
            <button id="submitUsername">Submit</button>
            <p id="feedback" style="color:red;"></p>
        </div>
    `;

    const input = document.getElementById('usernameInput') as HTMLInputElement;
    const submitButton = document.getElementById('submitUsername') as HTMLButtonElement;
    const feedback = document.getElementById('feedback')!;

    submitButton.addEventListener('click', async () => {
        const username = input.value.trim();

        if (!username) {
            feedback.textContent = 'Username is required.';
            return;
        }
        if (username.length > 16) {
            feedback.textContent = 'Username must be 16 characters or less.';
            return;
        }

        feedback.textContent = 'Setting username...';
        submitButton.disabled = true;

        try {
            // First verify we're authenticated
            const auth = await checkAuth();

            if (!auth || !auth.authenticated || !auth.needsUsername) {
                feedback.textContent = 'Invalid session. Please log in again.';
                setTimeout(() => window.location.href = '/', 2000);
                return;
            }

            // ✅ FIXED: Update the existing OAuth user instead of creating new user
            // The user already exists with google_id, we just need to set the name
            const response = await apiCall(API.users.create(), {
                method: 'POST',
                body: JSON.stringify({
                    name: username,
                    googleId: null, // Let backend handle OAuth user update
                    email: auth.email || null
                })
            });

            if (response.status === 201 || response.ok) {
                feedback.textContent = 'Username set successfully! Redirecting...';
                feedback.style.color = 'green';
                setTimeout(() => {
                    window.location.href = `/${username}`;
                }, 1000);
            } else {
                const error = await response.json();
                feedback.textContent = error.error || 'Failed to set username.';
                feedback.style.color = 'red';
                submitButton.disabled = false;
            }
        } catch (err) {
            feedback.textContent = 'Network error. Please try again.';
            feedback.style.color = 'red';
            submitButton.disabled = false;
            console.error('Set username error:', err);
        }
    });

    // Allow Enter key to submit
    input.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') {
            submitButton.click();
        }
    });
}