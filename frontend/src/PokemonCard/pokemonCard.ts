import '../style.css';

const app = document.querySelector<HTMLDivElement>('#app')!;
export { renderCardsBySetPage };

declare global {
    interface Window {
        editCard: (set: string, name: string) => void;
        deleteCard: (set: string, name: string) => void;
    }
}

window.editCard = editCard;
window.deleteCard = deleteCard;

// Interface for Pokemon Card with image URLs
interface PokemonCard {
    id: number;
    name: string;
    set: string;
    setNumber: string;
    hp?: string;
    type?: string;
    rarity?: string;
    weakness?: string;
    resistance?: string;
    retreatCost?: string;
    attacks?: string;
    abilities?: string;
    condition?: string;
    quantity?: number;
    imageUrlSmall?: string;
    imageUrlLarge?: string;
}

export function renderCardSetsPage() {
    app.innerHTML = `
        <h2>Pokémon Card Manager</h2>
        <div class="button-group">
            <button id="browseAllBtn">Browse All Cards</button>
            <button id="browseSetsBtn">Browse by Set</button>
            <button id="addCardBtn">Add Card</button>
            <button id="accountBtn">Account</button>
        </div>
        <div class="search-container">
            <input type="text" id="searchInput" placeholder="Search by name or set" />
            <button id="searchBtn">Search</button>
        </div>
        <div id="cardSets"></div>
    `;

    // Browse All Cards button
    document.getElementById('browseAllBtn')!.addEventListener('click', () => {
        history.pushState({}, '', '/cards/browse');
        renderBrowseAllCardsPage(1);
    });

    // Browse by Set button
    document.getElementById('browseSetsBtn')!.addEventListener('click', () => {
        history.pushState({}, '', '/cards/sets');
        renderSetListPage();
    });

    // Search functionality
    document.getElementById('searchBtn')!.addEventListener('click', () => {
        const query = (document.getElementById('searchInput') as HTMLInputElement).value.trim();
        if (query) {
            history.pushState({}, '', `/cards/search?name=${encodeURIComponent(query)}`);
            fetchAndRenderStrictCardSearch(query);
        }
    });

    document.getElementById('searchInput')!.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            const query = (e.target as HTMLInputElement).value.trim();
            if (query) {
                history.pushState({}, '', `/cards/search?name=${encodeURIComponent(query)}`);
                fetchAndRenderStrictCardSearch(query);
            }
        }
    });

    document.getElementById('addCardBtn')!.onclick = () => {
        const prevPath = location.pathname + location.search;

        app.innerHTML = `
            <h2>Add New Pokémon Card</h2>
            <form id="addCardForm">
                ${['name','set','setNumber','hp','type','rarity','weakness','resistance','retreatCost','attacks','abilities','condition','quantity'].map(field => `
                    <label>
                        ${field.charAt(0).toUpperCase() + field.slice(1)}:
                        <input type="text" name="${field}" />
                    </label>
                    <br />
                `).join('')}
                <button type="submit">Add Card</button>
                <button type="button" id="cancelAdd">Cancel</button>
            </form>
        `;

        document.getElementById('cancelAdd')!.addEventListener('click', () => {
            history.pushState({}, '', prevPath);
            if (prevPath.includes('/cards/search')) {
                const query = new URLSearchParams(prevPath.split('?')[1]).get('name') || '';
                fetchAndRenderStrictCardSearch(query);
            } else {
                renderCardSetsPage();
            }
        });

        document.getElementById('addCardForm')!.addEventListener('submit', async (e) => {
            e.preventDefault();
            const form = e.target as HTMLFormElement;
            const formData = new FormData(form);
            const data: any = {};
            formData.forEach((value, key) => {
                if (value) data[key] = value;
            });

            try {
                await fetch('http://localhost:8889/cards', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(data)
                });
                window.editCard(data.set, data.name);
            } catch (err) {
                alert('Failed to add card.');
                console.error(err);
            }
        });
    };

    document.getElementById('accountBtn')!.onclick = async () => {
        try {
            const res = await fetch('http://localhost:8889/users/me');
            if (res.ok) {
                const user = await res.json();
                history.pushState({}, '', `/account/${encodeURIComponent(user.name)}`);
                renderUserAccountPage(user.name);
            } else {
                history.pushState({}, '', '/login');
                renderLoginPage();
            }
        } catch (err) {
            history.pushState({}, '', '/login');
            renderLoginPage();
        }
    };
}

/**
 * NEW: Browse all cards with pagination
 */
function renderBrowseAllCardsPage(page: number = 1) {
    const pageSize = 50;

    app.innerHTML = `
        <h2>Browse All Cards</h2>
        <button id="goBackBtn">Back to Home</button>
        <div id="cardsList">Loading cards...</div>
        <div id="pagination"></div>
    `;

    document.getElementById('goBackBtn')!.addEventListener('click', () => {
        history.pushState({}, '', '/cards');
        renderCardSetsPage();
    });

    // Fetch all cards - we'll implement pagination on backend later
    fetch(`http://localhost:8889/cards/all`)
        .then(res => {
            if (!res.ok) throw new Error('Failed to fetch cards');
            return res.json();
        })
        .then(cards => {
            // Client-side pagination for now
            const totalPages = Math.ceil(cards.length / pageSize);
            const startIdx = (page - 1) * pageSize;
            const endIdx = startIdx + pageSize;
            const pageCards = cards.slice(startIdx, endIdx);

            renderCardList(pageCards);
            renderPagination(page, totalPages, 'browse');
        })
        .catch(err => {
            console.error('Error fetching cards:', err);
            document.getElementById('cardsList')!.innerHTML = '<p>Error loading cards. Please try again.</p>';
        });
}

/**
 * NEW: Render pagination controls
 */
function renderPagination(currentPage: number, totalPages: number, type: 'browse' | 'search', query?: string) {
    const paginationDiv = document.getElementById('pagination')!;

    if (totalPages <= 1) {
        paginationDiv.innerHTML = '';
        return;
    }

    let html = '<div class="pagination-controls">';

    // Previous button
    if (currentPage > 1) {
        html += `<button onclick="navigateToPage(${currentPage - 1}, '${type}', '${query || ''}')">Previous</button>`;
    }

    // Page numbers (show max 10 pages)
    const startPage = Math.max(1, currentPage - 5);
    const endPage = Math.min(totalPages, currentPage + 4);

    for (let i = startPage; i <= endPage; i++) {
        if (i === currentPage) {
            html += `<span class="current-page">${i}</span>`;
        } else {
            html += `<button onclick="navigateToPage(${i}, '${type}', '${query || ''}')">${i}</button>`;
        }
    }

    // Next button
    if (currentPage < totalPages) {
        html += `<button onclick="navigateToPage(${currentPage + 1}, '${type}', '${query || ''}')">Next</button>`;
    }

    html += `<span class="page-info">Page ${currentPage} of ${totalPages}</span>`;
    html += '</div>';

    paginationDiv.innerHTML = html;
}

/**
 * NEW: Browse by set - shows list of all sets
 */
function renderSetListPage() {
    app.innerHTML = `
        <h2>Browse by Set</h2>
        <button id="goBackBtn">Back to Home</button>
        <div id="setsList">Loading sets...</div>
    `;

    document.getElementById('goBackBtn')!.addEventListener('click', () => {
        history.pushState({}, '', '/cards');
        renderCardSetsPage();
    });

    // Fetch all cards and extract unique sets
    fetch(`http://localhost:8889/cards/all`)
        .then(res => {
            if (!res.ok) throw new Error('Failed to fetch cards');
            return res.json();
        })
        .then(cards => {
            // Get unique sets and count cards in each
            const setMap = new Map<string, number>();
            cards.forEach((card: PokemonCard) => {
                const count = setMap.get(card.set) || 0;
                setMap.set(card.set, count + 1);
            });

            // Sort sets alphabetically
            const sortedSets = Array.from(setMap.entries()).sort((a, b) => a[0].localeCompare(b[0]));

            const setsDiv = document.getElementById('setsList')!;
            setsDiv.innerHTML = `
                <div class="sets-grid">
                    ${sortedSets.map(([setName, count]) => `
                        <div class="set-card">
                            <h3>${setName}</h3>
                            <p>${count} cards</p>
                            <button onclick="window.viewSet('${setName}')">View Cards</button>
                        </div>
                    `).join('')}
                </div>
            `;
        })
        .catch(err => {
            console.error('Error fetching sets:', err);
            document.getElementById('setsList')!.innerHTML = '<p>Error loading sets. Please try again.</p>';
        });
}

// Make viewSet globally available
(window as any).viewSet = (setName: string) => {
    history.pushState({}, '', `/cards/${encodeURIComponent(setName)}`);
    renderCardsBySetPage(setName);
};

// Make navigateToPage globally available
(window as any).navigateToPage = (page: number, type: 'browse' | 'search', query: string) => {
    if (type === 'browse') {
        history.pushState({}, '', `/cards/browse?page=${page}`);
        renderBrowseAllCardsPage(page);
    } else if (type === 'search') {
        history.pushState({}, '', `/cards/search?name=${encodeURIComponent(query)}&page=${page}`);
        fetchAndRenderStrictCardSearch(query, page);
    }
};

function renderUserAccountPage(username: string) {
    app.innerHTML = `<h2>Welcome, ${username}</h2><p>Account details here.</p>`;
}

function renderLoginPage() {
    app.innerHTML = `
        <h2>Login</h2>
        <p>Please log in to continue.</p>
        <button onclick="window.location.href='http://localhost:5173/'">Back to Home</button>
    `;
}

function fetchAndRenderStrictCardSearch(query: string, page: number = 1) {
    app.innerHTML = `
        <h2>Search Results for "${query}"</h2>
        <button id="goBackBtn">Go Back</button>
        <div id="cardsList">Searching...</div>
        <div id="pagination"></div>
    `;

    document.getElementById('goBackBtn')!.addEventListener('click', () => {
        history.pushState({}, '', '/cards');
        renderCardSetsPage();
    });

    fetch(`http://localhost:8889/cards/search?name=${encodeURIComponent(query)}`)
        .then(res => {
            if (!res.ok) throw new Error('Failed to fetch cards');
            return res.json();
        })
        .then(cards => {
            // Pagination for search results
            const pageSize = 50;
            const totalPages = Math.ceil(cards.length / pageSize);
            const startIdx = (page - 1) * pageSize;
            const endIdx = startIdx + pageSize;
            const pageCards = cards.slice(startIdx, endIdx);

            renderCardList(pageCards);
            if (totalPages > 1) {
                renderPagination(page, totalPages, 'search', query);
            }
        })
        .catch(err => {
            console.error('Error fetching search results:', err);
            document.getElementById('cardsList')!.innerHTML = '<p>Error loading search results. Please try again.</p>';
        });
}

function renderCardsBySetPage(set: string) {
    app.innerHTML = `
        <h2>Cards in Set: ${set}</h2>
        <button id="goBackBtn">Go Back to Sets</button>
        <div id="cardsList">Loading...</div>
    `;

    document.getElementById('goBackBtn')!.addEventListener('click', () => {
        history.pushState({}, '', '/cards/sets');
        renderSetListPage();
    });

    fetch(`http://localhost:8889/cards/${encodeURIComponent(set)}`)
        .then(res => {
            if (!res.ok) throw new Error('Failed to fetch cards');
            return res.json();
        })
        .then(cards => {
            // Sort by set number
            cards.sort((a: any, b: any) => {
                const aNum = parseInt(a.setNumber) || 0;
                const bNum = parseInt(b.setNumber) || 0;
                return aNum - bNum;
            });
            renderCardList(cards);
        })
        .catch(err => {
            console.error('Error fetching cards:', err);
            document.getElementById('cardsList')!.innerHTML = '<p>Error loading cards. Please try again.</p>';
        });
}

function renderCardList(cards: PokemonCard[]) {
    const list = document.getElementById('cardsList')!;
    if (!cards.length) {
        list.innerHTML = `<p>No cards found.</p>`;
        return;
    }

    list.innerHTML = `
        <div class="view-toggle">
            <button id="gridViewBtn">Grid View</button>
            <button id="listViewBtn">List View</button>
        </div>
        <div id="cardsContainer" class="cards-grid">
            ${cards.map((card: PokemonCard) => renderCardItem(card, 'grid')).join('')}
        </div>
    `;

    // Toggle between grid and list view
    document.getElementById('gridViewBtn')!.addEventListener('click', () => {
        const container = document.getElementById('cardsContainer')!;
        container.className = 'cards-grid';
        container.innerHTML = cards.map(card => renderCardItem(card, 'grid')).join('');
    });

    document.getElementById('listViewBtn')!.addEventListener('click', () => {
        const container = document.getElementById('cardsContainer')!;
        container.className = 'cards-list';
        container.innerHTML = cards.map(card => renderCardItem(card, 'list')).join('');
    });
}

function renderCardItem(card: PokemonCard, viewType: 'grid' | 'list'): string {
    const imageHtml = card.imageUrlSmall
        ? `<img src="${card.imageUrlSmall}" alt="${card.name}" class="card-image" loading="lazy" />`
        : `<div class="card-image-placeholder">No Image</div>`;

    if (viewType === 'grid') {
        return `
            <div class="card-grid-item">
                ${imageHtml}
                <div class="card-info">
                    <h4>${card.name || 'Unnamed'}</h4>
                    <p class="card-meta">${card.set} #${card.setNumber || '?'}</p>
                    <p class="card-hp">HP ${card.hp || '??'}</p>
                    <p class="card-type">${card.type || 'N/A'}</p>
                    <div class="card-actions">
                        <button onclick="window.editCard('${card.set}', '${card.name}')">Edit</button>
                        <button onclick="window.deleteCard('${card.set}', '${card.name}')">Delete</button>
                    </div>
                </div>
            </div>
        `;
    } else {
        return `
            <div class="card-list-item">
                ${imageHtml}
                <div class="card-details">
                    <h3>${card.name || 'Unnamed'} - HP ${card.hp || '??'} (#${card.setNumber || '?'})</h3>
                    <p><strong>Type:</strong> ${card.type || 'N/A'}</p>
                    <p><strong>Rarity:</strong> ${card.rarity || 'Unknown'}</p>
                    <p><strong>Weakness:</strong> ${card.weakness || 'None'}</p>
                    <p><strong>Resistance:</strong> ${card.resistance || 'None'}</p>
                    <p><strong>Retreat:</strong> ${card.retreatCost || 'N/A'}</p>
                    <p><strong>Attacks:</strong> ${card.attacks || 'None'}</p>
                    <p><strong>Abilities:</strong> ${card.abilities || 'None'}</p>
                    <p><strong>Condition:</strong> ${card.condition || 'Unknown'} | <strong>Quantity:</strong> ${card.quantity || 0}</p>
                    <button onclick="window.editCard('${card.set}', '${card.name}')">Edit</button>
                    <button onclick="window.deleteCard('${card.set}', '${card.name}')">Delete</button>
                </div>
            </div>
        `;
    }
}

function editCard(set: string, name: string) {
    fetch(`http://localhost:8889/cards/set/${encodeURIComponent(set)}/name/${encodeURIComponent(name)}`)
        .then(res => res.json())
        .then(card => {
            app.innerHTML = `
                <h2>Edit Pokémon Card</h2>
                <form id="editCardForm">
                    ${['name','set','setNumber','hp','type','rarity','weakness','resistance','retreatCost','attacks','abilities','condition','quantity'].map(field => `
                        <label>
                            ${field.charAt(0).toUpperCase() + field.slice(1)}:
                            <input type="text" name="${field}" value="${card[field] || ''}" />
                        </label>
                        <br />
                    `).join('')}
                    <button type="submit">Save Changes</button>
                    <button type="button" id="cancelEdit">Cancel</button>
                </form>
            `;

            document.getElementById('cancelEdit')!.addEventListener('click', () => {
                history.back();
            });

            document.getElementById('editCardForm')!.addEventListener('submit', async (e) => {
                e.preventDefault();
                const form = e.target as HTMLFormElement;
                const formData = new FormData(form);
                const data: any = { set, name };
                formData.forEach((value, key) => {
                    if (value) data[key] = value;
                });

                try {
                    await fetch(`http://localhost:8889/cards/edit?${new URLSearchParams(data)}`, {
                        method: 'PUT'
                    });
                    window.editCard(data.set, data.name);
                } catch (err) {
                    alert('Failed to update card.');
                    console.error(err);
                }
            });
        });
}

function deleteCard(set: string, name: string) {
    if (!confirm(`Delete card: ${name} from set: ${set}?`)) return;
    fetch(`http://localhost:8889/cards/set/${encodeURIComponent(set)}/name/${encodeURIComponent(name)}`, {
        method: 'DELETE'
    })
        .then(res => {
            if (!res.ok) throw new Error('Delete failed');
            renderCardsBySetPage(set);
        })
        .catch(err => {
            alert('Failed to delete card.');
            console.error(err);
        });
}