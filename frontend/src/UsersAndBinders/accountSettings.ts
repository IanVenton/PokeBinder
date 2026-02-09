// src/UsersAndBinders/accountSettings.ts
import '../style.css';

export function renderAccountSettings(username: string) {
    const app = document.querySelector<HTMLDivElement>('#app')!;

    app.innerHTML = `
    <div class="user-input-section">
      <h2>Account Settings</h2>
      <input type="text" id="newName" placeholder="New Username" />
      <input type="text" id="newUserId" placeholder="New User ID" />
      <button id="updateNameBtn">Update Name</button>
      <button id="updateUserIdBtn">Update User ID</button>
      <hr />
      <button id="deleteAccountBtn" style="background-color: crimson;">Delete Account</button>
      <p id="settingsStatus"></p>
      <button id="backToAccount">← Back to Account</button>
    </div>
  `;

    const status = document.getElementById('settingsStatus')!;

    document.getElementById('updateNameBtn')!.addEventListener('click', async () => {
        const newName = (document.getElementById('newName') as HTMLInputElement).value.trim();
        if (!newName || newName === username) {
            status.textContent = 'Enter a new name.';
            return;
        }

        try {
            const res = await fetch(`http://localhost:8889/users/rename?oldName=${username}&newName=${newName}`, {
                method: 'PUT'
            });
            const msg = await res.json();
            if (!res.ok) {
                status.textContent = msg.error || 'Rename failed.';
                return;
            }
            status.textContent = 'Name updated successfully!';
            setTimeout(() => {
                history.pushState({}, '', `/${newName}`);
                import('./account').then(mod => mod.renderAccount(newName));
            }, 1000);
        } catch {
            status.textContent = 'Server error on name update.';
        }
    });

    document.getElementById('updateUserIdBtn')!.addEventListener('click', async () => {
        const newUserId = (document.getElementById('newUserId') as HTMLInputElement).value.trim();
        if (!newUserId) {
            status.textContent = 'Enter a new user ID.';
            return;
        }

        try {
            const res = await fetch(`http://localhost:8889/users/edit?name=${username}&userId=${newUserId}`, {
                method: 'PUT'
            });
            const msg = await res.json();
            if (!res.ok) {
                status.textContent = msg.error || 'Failed to update user ID.';
                return;
            }
            status.textContent = 'User ID updated!';
        } catch {
            status.textContent = 'Server error on user ID update.';
        }
    });

    document.getElementById('deleteAccountBtn')!.addEventListener('click', async () => {
        if (!confirm('Are you sure you want to delete your account? This cannot be undone.')) return;

        try {
            // First delete all binders by fetching user binders then removing each
            const bindersRes = await fetch(`http://localhost:8889/binder/${username}`);
            const binders = await bindersRes.json();

            if (Array.isArray(binders)) {
                for (const binderName of binders) {
                    await fetch(`http://localhost:8889/binder/delete?user=${username}&binderName=${encodeURIComponent(binderName)}`, {
                        method: 'DELETE'
                    });
                }
            }

            // Then delete the user
            const res = await fetch(`http://localhost:8889/users/name/${username}`, {
                method: 'DELETE'
            });
            const msg = await res.json();
            if (!res.ok) {
                status.textContent = msg.error || 'Failed to delete user.';
                return;
            }
            status.textContent = 'Account deleted.';
            setTimeout(() => {
                history.pushState({}, '', '/');
                import('./login').then(mod => {
                    const container = document.createElement('div');
                    container.id = 'pageContent';
                    document.querySelector('#app')!.innerHTML = `<div class="home-screen"><h1>Welcome to Pokémon Binder</h1></div>`;
                    document.querySelector('#app')!.appendChild(container);
                    mod.renderLogin(container, (username: string) => {
                        history.pushState({}, '', `/${username}`);
                        import('./account').then(mod => mod.renderAccount(username));
                    });
                });
            }, 1000);
        } catch {
            status.textContent = 'Error deleting account.';
        }
    });

    document.getElementById('backToAccount')!.addEventListener('click', () => {
        history.pushState({}, '', `/${username}`);
        import('./account').then(mod => mod.renderAccount(username));
    });
}