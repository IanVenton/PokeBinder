// src/router.ts

export type RouteResult =
    | { type: 'login' }
    | { type: 'register' }
    | { type: 'cards'; set?: string }
    | { type: 'set-user' }
    | { type: 'account'; username: string }
    | { type: 'binder'; username: string; binderName: string }
    | { type: 'settings'; username?: string }
    | { type: 'unknown' };

export function resolveRoute(path: string): RouteResult {
    const parts = path.split('/').filter((p): p is string => typeof p === 'string' && p.length > 0);

    if (parts.length === 0) return { type: 'login' };

    if (parts.length === 1) {
        const segment: string = parts[0]!;
        switch (segment) {
            case 'register':
                return { type: 'register' };
            case 'cards':
                return { type: 'cards' };
            case 'set-user':
                return { type: 'set-user' };
            case 'settings':
                return { type: 'settings' };
            default:
                return { type: 'account', username: segment };
        }
    }

    if (parts.length === 2) {
        const [first, second] = parts;
        if (first === 'cards') {
            return { type: 'cards', set: decodeURIComponent(second!) };
        } else if (first === 'settings') {
            return { type: 'settings', username: decodeURIComponent(second!) };
        } else {
            return {
                type: 'binder',
                username: decodeURIComponent(first!),
                binderName: decodeURIComponent(second!),
            };
        }
    }

    return { type: 'unknown' };
}
