// src/main.ts
import './style.css';
import { renderLogin } from './UsersAndBinders/login';
import { renderSetUsernamePrompt } from './UsersAndBinders/renderSetUsernamePrompt';
import { checkAuth, verifyUserAccess } from './auth/authService';

const app = document.querySelector<HTMLDivElement>('#app')!;

function setAppContent(html: string) {
    app.innerHTML = html;
}

function showLoading() {
    app.innerHTML = '<div style="text-align: center; padding: 4rem;"><h2>Loading...</h2></div>';
}

function showUnauthorized() {
    app.innerHTML = `
        <div style="text-align: center; padding: 4rem;">
            <h2>⚠️ Unauthorized Access</h2>
            <p>You don't have permission to view this page.</p>
            <button id="goHome" style="margin-top: 1rem;">Go to Login</button>
        </div>
    `;
    document.getElementById('goHome')?.addEventListener('click', () => {
        window.location.href = '/';
    });
}

function loadLoginScreen() {
    setAppContent(`<div id="pageContent"></div>`);
    const container = document.getElementById('pageContent')!;
    renderLogin(container, (username: string) => {
        history.pushState({}, '', `/${username}`);
        loadAccountPage(username);
    });
}

async function loadAccountPage(username: string) {
    showLoading();

    // ✅ CHECK AUTH: Verify user is authenticated as this username
    const hasAccess = await verifyUserAccess(username);

    if (!hasAccess) {
        console.warn(`Unauthorized attempt to access account: ${username}`);
        showUnauthorized();
        return;
    }

    app.innerHTML = '';
    import('./UsersAndBinders/account').then(mod => mod.renderAccount(username));
}

async function loadBinderPage(username: string, binderName: string) {
    showLoading();

    // ✅ CHECK AUTH: Verify user is authenticated as this username
    const hasAccess = await verifyUserAccess(username);

    if (!hasAccess) {
        console.warn(`Unauthorized attempt to access binder: ${username}/${binderName}`);
        showUnauthorized();
        return;
    }

    import('./UsersAndBinders/myBinders').then(mod => mod.renderBinderPage(username, binderName));
}

function loadRegisterPage() {
    import('./UsersAndBinders/createAccount').then(mod => mod.renderCreateAccount());
}

async function loadSettingsPage(username: string) {
    showLoading();

    // ✅ CHECK AUTH: Verify user is authenticated as this username
    const hasAccess = await verifyUserAccess(username);

    if (!hasAccess) {
        console.warn(`Unauthorized attempt to access settings: ${username}`);
        showUnauthorized();
        return;
    }

    import('./UsersAndBinders/accountSettings').then(mod => mod.renderAccountSettings(username));
}

function loadCardsPage(set?: string) {
    // Cards page doesn't require authentication
    import('./PokemonCard/pokemonCard').then(mod => {
        set ? mod.renderCardsBySetPage(set) : mod.renderCardSetsPage();
    }).catch(err => {
        console.error('Failed to load cards:', err);
        app.innerHTML = '<p>Error loading cards.</p>';
    });
}

async function loadSetUsernamePage() {
    // Check if user is authenticated but needs username
    const auth = await checkAuth();

    if (!auth || !auth.authenticated) {
        console.warn('Not authenticated, redirecting to login');
        window.location.href = '/';
        return;
    }

    if (!auth.needsUsername) {
        // User already has username, redirect to their account
        console.log('User already has username, redirecting');
        window.location.href = `/${auth.name}`;
        return;
    }

    renderSetUsernamePrompt();
}

async function handleRoute(): Promise<void> {
    const path = window.location.pathname.slice(1);
    const parts = path.split('/');

    if (!path) {
        // Check if already logged in
        const auth = await checkAuth();
        if (auth && auth.authenticated && auth.name && !auth.needsUsername) {
            // Already logged in, redirect to account
            window.location.href = `/${auth.name}`;
            return;
        }
        loadLoginScreen();
    } else if (path === '') {
        // Check if already logged in
        const auth = await checkAuth();
        if (auth && auth.authenticated && auth.name && !auth.needsUsername) {
            // Already logged in, redirect to account
            window.location.href = `/${auth.name}`;
            return;
        }
        loadLoginScreen();
    } else if (path === 'register') {
        loadRegisterPage();
    } else if (path === 'cards') {
        loadCardsPage();
    } else if (path === 'set-username') {
        await loadSetUsernamePage();
    } else if (parts.length === 2) {
        const [first, second] = parts;
        if (second) {
            if (first === 'cards') {
                loadCardsPage(decodeURIComponent(second));
            } else if (first === 'settings') {
                await loadSettingsPage(second);
            } else {
                await loadBinderPage(first, decodeURIComponent(second));
            }
        } else {
            loadLoginScreen();
        }
    } else if (parts.length === 1 && parts[0]) {
        await loadAccountPage(parts[0]);
    } else {
        loadLoginScreen();
    }
}

// Initial route handler
handleRoute();

// Handle browser back/forward
window.onpopstate = handleRoute;