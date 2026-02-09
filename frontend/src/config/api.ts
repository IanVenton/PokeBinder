// src/config/api.ts

const BASE_URL = 'http://localhost:8889';

export const apiCall = (url: string, options: RequestInit = {}) => {
    return fetch(url, {
        ...options,
        credentials: 'include',  // CRITICAL: Include cookies for CORS
        headers: {
            'Content-Type': 'application/json',
            ...options.headers,
        },
    });
};

export const API = {
    users: {
        me: () => `${BASE_URL}/users/me`,
        byName: (name: string) => `${BASE_URL}/users/name/${encodeURIComponent(name)}`,
        create: () => `${BASE_URL}/users`,
        rename: (oldName: string, newName: string) =>
            `${BASE_URL}/users/rename?oldName=${encodeURIComponent(oldName)}&newName=${encodeURIComponent(newName)}`,
        edit: (name: string, userId: string) =>
            `${BASE_URL}/users/edit?name=${encodeURIComponent(name)}&userId=${encodeURIComponent(userId)}`,
        delete: (name: string) => `${BASE_URL}/users/name/${encodeURIComponent(name)}`,
    },
    binder: {
        list: (username: string) => `${BASE_URL}/binder/${encodeURIComponent(username)}`,
        get: (username: string, binderName: string) =>
            `${BASE_URL}/binder/${encodeURIComponent(username)}/${encodeURIComponent(binderName)}`,
        create: (username: string, binderName: string) =>
            `${BASE_URL}/binder/add`,
        rename: (username: string, oldName: string, newName: string) =>
            `${BASE_URL}/binder/rename`,
        delete: (username: string, binderName: string) =>
            `${BASE_URL}/binder/${encodeURIComponent(username)}/${encodeURIComponent(binderName)}`,
        addCard: (username: string, binderName: string, cardName: string, cardSet: string, quantity: number) =>
            `${BASE_URL}/binder/${encodeURIComponent(username)}/${encodeURIComponent(binderName)}/add/${encodeURIComponent(cardName)}/${encodeURIComponent(cardSet)}?quantity=${quantity}`,
        removeCard: (username: string, binderName: string, cardSet: string, setNumber: string, cardName: string) =>
            `${BASE_URL}/binder/remove-card?user=${encodeURIComponent(username)}&cardSet=${encodeURIComponent(cardSet)}&cardName=${encodeURIComponent(cardName)}&setNumber=${encodeURIComponent(setNumber)}&binderName=${encodeURIComponent(binderName)}`,
        updateCard: (username: string, binderName: string, cardSet: string, setNumber: string, cardName: string, quantity: number) =>
            `${BASE_URL}/binder/update-card?user=${encodeURIComponent(username)}&cardSet=${encodeURIComponent(cardSet)}&cardName=${encodeURIComponent(cardName)}&setNumber=${encodeURIComponent(setNumber)}&quantity=${quantity}&binderName=${encodeURIComponent(binderName)}`,
    },
    cards: {
        all: () => `${BASE_URL}/cards/all`,
        search: (name: string) => `${BASE_URL}/cards/search?name=${encodeURIComponent(name)}`,
        bySet: (set: string) => `${BASE_URL}/cards/${encodeURIComponent(set)}`,
    },
};