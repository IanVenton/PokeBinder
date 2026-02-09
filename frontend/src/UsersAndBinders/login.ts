// src/UsersAndBinders/login.ts
import '../login.css'; // ✅ use './' if login.css is in the same folder

export function renderLogin(container: HTMLElement, onLoginSuccess: (username: string) => void) {
    container.innerHTML = `
    <div class="login-card">
      <img class="login-logo" src="/src/Images/Aipom.png" alt="Aipom logo" />
      <h2>Search for a Binder</h2>
      <input type="text" id="username" placeholder="Enter username" />
      <button id="submitUser">Search</button>
      <button id="registerBtn">Register</button>
      <hr />
      <button id="googleLogin" class="google-btn">Sign in with Google</button>
      <div id="output"></div>
    </div>
  `;

    const usernameInput = document.getElementById('username') as HTMLInputElement;
    const submitBtn = document.getElementById('submitUser') as HTMLButtonElement;
    const output = document.getElementById('output')!;
    const googleBtn = document.getElementById('googleLogin') as HTMLButtonElement;

    usernameInput.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') submitBtn.click();
    });

    submitBtn.addEventListener('click', () => {
        const username = usernameInput.value.trim();
        output.textContent = '';

        if (!username) {
            output.textContent = 'Please enter a username.';
            return;
        }

        // ✅ Skip fetch; let the backend validate username after navigation
        onLoginSuccess(username);
    });

    document.getElementById('registerBtn')?.addEventListener('click', () => {
        history.pushState({}, '', '/register');
        import('./createAccount').then(mod => mod.renderCreateAccount());
    });

    googleBtn.addEventListener('click', () => {
        window.location.href = '/oauth2/authorization/google';
    });
}
