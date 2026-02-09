// src/UsersAndBinders/createAccount.ts
import '../login.css';

export function renderCreateAccount() {
    const app = document.querySelector<HTMLDivElement>('#app')!;

    app.innerHTML = `
    <div class="login-card">
      <img class="login-logo" src="/src/Images/Psy.png" alt="Psyduck logo" />
      <h2>Create Account</h2>
      <input type="text" id="newUsername" placeholder="Username" />
      <input type="text" id="userId" placeholder="User ID (optional)" />
      <button id="createAccountBtn">Create Account</button>
      <p id="registerStatus"></p>
      <button id="backToLogin">← Back to Login</button>
    </div>
  `;

    const usernameInput = document.getElementById('newUsername') as HTMLInputElement;
    const userIdInput = document.getElementById('userId') as HTMLInputElement;
    const status = document.getElementById('registerStatus')!;

    document.getElementById('createAccountBtn')!.addEventListener('click', async () => {
        const name = usernameInput.value.trim();
        const userId = userIdInput.value.trim();

        if (!name) {
            status.textContent = 'Username is required.';
            return;
        }

        try {
            const response = await fetch('http://localhost:8889/users', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ name, userId: userId || undefined })
            });
            const result = await response.json();

            if (!response.ok) {
                status.textContent = result.error || 'Failed to create user.';
                return;
            }

            status.textContent = 'Account created successfully!';
            setTimeout(() => {
                history.pushState({}, '', `/${name}`);
                import('./account').then(mod => mod.renderAccount(name));
            }, 700);
        } catch (err) {
            status.textContent = 'Error creating account.';
        }
    });

    document.getElementById('backToLogin')!.addEventListener('click', () => {
        history.pushState({}, '', '/');
        import('./login').then(mod => {
            const container = document.createElement('div');
            container.id = 'pageContent';
            document.querySelector('#app')!.innerHTML = `<div class="home-screen"><h1>Welcome to Pokémon Binder</h1></div>`;
            document.querySelector('#app')!.appendChild(container);
            mod.renderLogin(container, (username: string) => {
                history.pushState({}, '', `/${username}`);
                import('./account').then(accountMod => accountMod.renderAccount(username));
            });
        });
    });
}
