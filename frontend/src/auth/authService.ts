// src/auth/authService.ts
import { apiCall, API } from '../config/api';

export interface AuthUser {
    authenticated: boolean;
    name?: string;
    email?: string;
    id?: number;
    needsUsername?: boolean;
}

/**
 * Check if the current user is authenticated
 * Returns the authenticated user or null
 */
export async function checkAuth(): Promise<AuthUser | null> {
    try {
        const response = await apiCall(API.users.me());

        if (!response.ok) {
            console.log('Not authenticated:', response.status);
            return null;
        }

        const data = await response.json();

        if (!data.authenticated) {
            return null;
        }

        return data as AuthUser;
    } catch (error) {
        console.error('Auth check failed:', error);
        return null;
    }
}

/**
 * Logout the current user
 */
export async function logout(): Promise<boolean> {
    try {
        const response = await apiCall('http://localhost:8889/logout', {
            method: 'POST'
        });

        return response.ok;
    } catch (error) {
        console.error('Logout failed:', error);
        return false;
    }
}

/**
 * Check if the current authenticated user matches the requested username
 * Returns true if user is authenticated AND matches the username
 */
export async function verifyUserAccess(requestedUsername: string): Promise<boolean> {
    const auth = await checkAuth();

    if (!auth || !auth.authenticated) {
        return false;
    }

    // User needs to set username
    if (auth.needsUsername) {
        return false;
    }

    // Check if authenticated user matches requested username
    return auth.name === requestedUsername;
}