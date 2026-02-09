// src/UsersAndBinders/myBinders.ts
import '../style.css';
import { apiCall, API } from '../config/api';

export function renderBinderPage(username: string, binderName: string) {
    if (!username || !binderName) {
        console.error('Missing username or binder name');
        document.querySelector<HTMLDivElement>('#app')!.innerHTML = '<p>Invalid binder route. Please go back.</p>';
        return;
    }

    const app = document.querySelector<HTMLDivElement>('#app')!;

    app.innerHTML = `
    <div class="binder-detail-section">
      <h2>${username}'s Binder: ${binderName}</h2>
      <div class="binder-nav">
        <button id="backToAccount">← Back</button>
        <button id="addCardBtn">Add Card</button>
        <button id="toggleDeleteMode">Delete Cards</button>
        <button id="deleteSelectedBtn" style="display:none">Delete Selected</button>
        <button id="toggleEditMode">Edit Quantities</button>
        <button id="editSelectedBtn" style="display:none">Update Quantities</button>
      </div>
      <div id="binderCardSearch" style="margin: 1em 0;"></div>
      <div id="binderCards"></div>
    </div>
  `;

    document.getElementById('backToAccount')!.addEventListener('click', () => {
        history.pushState({}, '', `/${username}`);
        import('./account').then(mod => mod.renderAccount(username));
    });

    document.getElementById('addCardBtn')!.addEventListener('click', async () => {
        const searchArea = document.getElementById('binderCardSearch')!;
        searchArea.innerHTML = `
      <input id="binderSearchInput" type="text" placeholder="Search cards..." />
      <button id="binderSearchBtn">Search</button>
      <div id="binderSearchResults" style="display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 1rem; margin-top: 1rem;"></div>
    `;

        const performSearch = async () => {
            const query = (document.getElementById('binderSearchInput') as HTMLInputElement).value.trim();
            if (!query) return;

            const resultsEl = document.getElementById('binderSearchResults')!;
            resultsEl.innerHTML = '<p>Searching...</p>';

            try {
                const endpoint = query.toLowerCase() === 'all'
                    ? API.cards.all()
                    : API.cards.search(query);

                const res = await apiCall(endpoint);
                const cards = await res.json();

                if (!cards.length) {
                    resultsEl.innerHTML = '<p>No cards found.</p>';
                    return;
                }

                resultsEl.innerHTML = cards.map((card: any, index: number) => `
                    <div class="card-result" style="border: 1px solid #555; border-radius: 8px; padding: 8px; background: #2a2a2a; display: flex; flex-direction: column; align-items: center;">
                        ${card.imageUrlSmall ? `<img src="${card.imageUrlSmall}" alt="${card.name}" style="width: 100%; max-width: 180px; border-radius: 6px; margin-bottom: 8px;" />` : ''}
                        <strong style="text-align: center; margin-bottom: 4px;">${card.name}</strong>
                        <p style="font-size: 0.9em; color: #aaa; margin: 4px 0;">${card.set} #${card.setNumber}</p>
                        <div style="display: flex; gap: 8px; align-items: center; margin-top: 8px;">
                            <label style="font-size: 0.9em;">Qty:</label>
                            <input type="number" id="qty-${index}" min="1" value="1" style="width: 60px; padding: 4px; background: #1e1e1e; border: 1px solid #555; color: white; border-radius: 4px;" />
                        </div>
                        <button 
                            data-index="${index}" 
                            data-name="${card.name}" 
                            data-set="${card.set}" 
                            data-setnumber="${card.setNumber}"
                            style="margin-top: 8px; width: 100%; padding: 8px; background: #535bf2; color: white; border: none; border-radius: 6px; cursor: pointer;"
                        >Add to Binder</button>
                    </div>
                `).join('');

                resultsEl.querySelectorAll('button[data-index]').forEach(btn => {
                    btn.addEventListener('click', async (event) => {
                        const button = event.currentTarget as HTMLButtonElement;
                        const cardName = button.dataset.name!;
                        const cardSet = button.dataset.set!;
                        const setNumber = button.dataset.setnumber!;
                        const index = button.dataset.index!;
                        const quantity = +(document.getElementById(`qty-${index}`) as HTMLInputElement).value;

                        button.textContent = 'Adding...';
                        button.disabled = true;

                        try {
                            const addCardUrl = `${API.binder.get(username, binderName)}/add-card`;
                            const res = await apiCall(addCardUrl, {
                                method: 'POST',
                                body: JSON.stringify({
                                    name: cardName,
                                    set: cardSet,
                                    setNumber: setNumber,
                                    quantity: quantity
                                })
                            });

                            if (res.ok) {
                                button.textContent = '✓ Added';
                                button.style.background = '#22c55e';
                                setTimeout(() => renderBinderPage(username, binderName), 500);
                            } else {
                                button.textContent = 'Failed';
                                button.style.background = '#ef4444';
                                button.disabled = false;
                            }
                        } catch (error) {
                            console.error('Error adding card:', error);
                            button.textContent = 'Error';
                            button.style.background = '#ef4444';
                            button.disabled = false;
                        }
                    });
                });
            } catch (error) {
                console.error('Search error:', error);
                resultsEl.innerHTML = '<p>Error searching cards. Please try again.</p>';
            }
        };

        document.getElementById('binderSearchBtn')!.addEventListener('click', performSearch);
        document.getElementById('binderSearchInput')!.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') performSearch();
        });
    });

    let deleteMode = false;
    document.getElementById('toggleDeleteMode')!.addEventListener('click', () => {
        deleteMode = !deleteMode;
        document.getElementById('deleteSelectedBtn')!.style.display = deleteMode ? 'inline-block' : 'none';
        renderCards(deleteMode);
    });

    document.getElementById('deleteSelectedBtn')!.addEventListener('click', async () => {
        const cardsDisplay = document.getElementById('binderCards')!;
        const checkboxes = cardsDisplay.querySelectorAll('input[type="checkbox"]');
        const deletes = Array.from(checkboxes).filter((c: any) => c.checked).map((c: any) => JSON.parse(c.value));

        await Promise.all(deletes.map((card) => {
            const url = API.binder.removeCard(username, binderName, card.cardSet, card.setNumber, card.cardName);
            return apiCall(url, { method: 'DELETE' });
        }));

        renderBinderPage(username, binderName);
    });

    let editMode = false;
    document.getElementById('toggleEditMode')!.addEventListener('click', () => {
        editMode = !editMode;
        document.getElementById('editSelectedBtn')!.style.display = editMode ? 'inline-block' : 'none';
        renderCards(false, editMode);
    });

    document.getElementById('editSelectedBtn')!.addEventListener('click', async () => {
        const inputs = document.querySelectorAll('input[data-card]');
        const updates = Array.from(inputs).map((inputEl: any) => {
            const { cardSet, cardName, setNumber } = JSON.parse(inputEl.dataset.card);
            const quantity = Math.max(0, parseInt(inputEl.value));
            const url = API.binder.updateCard(username, binderName, cardSet, setNumber, cardName, quantity);
            return apiCall(url, { method: 'PATCH' });
        });
        await Promise.all(updates);
        renderBinderPage(username, binderName);
    });

    async function renderCards(showCheckboxes: boolean = false, showQuantityInputs: boolean = false) {
        const cardsDisplay = document.getElementById('binderCards')!;

        try {
            const res = await apiCall(API.binder.get(username, binderName));
            const binderCards = await res.json();

            if (!binderCards || binderCards.length === 0 || binderCards.message === "This binder is empty") {
                cardsDisplay.innerHTML = '<p>No cards in this binder.</p>';
                return;
            }

            // ✅ FIXED: Fetch card details (including images) from Pokemon_Cards table
            const cardsWithImages = await Promise.all(
                binderCards.map(async (binderCard: any) => {
                    try {
                        // Fetch full card details from Pokemon_Cards
                        const cardRes = await apiCall(`http://localhost:8889/cards/set/${encodeURIComponent(binderCard.cardSet)}/name/${encodeURIComponent(binderCard.cardName)}`);
                        if (cardRes.ok) {
                            const fullCard = await cardRes.json();
                            return {
                                ...binderCard,
                                imageUrlSmall: fullCard.imageUrlSmall,
                                imageUrlLarge: fullCard.imageUrlLarge
                            };
                        }
                    } catch (error) {
                        console.warn(`Could not fetch image for ${binderCard.cardName}:`, error);
                    }
                    return binderCard;
                })
            );

            // ✅ FIXED: Filter out cards without images
            const cardsToDisplay = cardsWithImages.filter(card => card.imageUrlSmall);

            if (cardsToDisplay.length === 0) {
                cardsDisplay.innerHTML = '<p>No cards with images found in this binder.</p>';
                return;
            }

            // Display cards in grid with images
            cardsDisplay.innerHTML = `
                <h4>Cards in ${binderName} (${cardsToDisplay.length} cards)</h4>
                <div style="display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 1.5rem; margin-top: 1rem;">
                    ${cardsToDisplay.map((card: any) => `
                        <div class="binder-card" style="border: 1px solid #555; border-radius: 12px; padding: 16px; background: #2a2a2a; display: flex; flex-direction: column; align-items: center; position: relative;">
                            ${showCheckboxes ? `<input type="checkbox" value='${JSON.stringify({ cardSet: card.cardSet, cardName: card.cardName, setNumber: card.setNumber })}' style="position: absolute; top: 12px; left: 12px;" />` : ''}
                            <img src="${card.imageUrlSmall}" alt="${card.cardName}" style="width: 100%; max-width: 250px; border-radius: 8px; margin-bottom: 12px;" onerror="this.parentElement.style.display='none'" />
                            <strong style="text-align: center; margin-bottom: 6px; font-size: 1.1em;">${card.cardName || ''}</strong>
                            <p style="font-size: 0.95em; color: #aaa; margin: 4px 0;">${card.cardSet || ''} #${card.setNumber || ''}</p>
                            
                            ${showQuantityInputs
                ? `<div style="display: flex; gap: 8px; align-items: center; margin-top: 12px; width: 100%;">
                                    <label style="font-size: 0.95em;">Qty:</label>
                                    <input type="number" min="0" value="${card.quantity}" data-card='${JSON.stringify({ cardSet: card.cardSet, cardName: card.cardName, setNumber: card.setNumber })}' style="flex: 1; padding: 6px; background: #1e1e1e; border: 1px solid #555; color: white; border-radius: 4px; font-size: 1em;" />
                                   </div>`
                : `<div style="display: flex; align-items: center; gap: 12px; margin-top: 12px; background: #1e1e1e; padding: 8px 12px; border-radius: 8px;">
                                    <button 
                                        class="qty-decrease" 
                                        data-card='${JSON.stringify({ cardSet: card.cardSet, cardName: card.cardName, setNumber: card.setNumber, quantity: card.quantity })}'
                                        style="width: 32px; height: 32px; background: #ef4444; color: white; border: none; border-radius: 6px; cursor: pointer; font-size: 1.2em; font-weight: bold;"
                                    >−</button>
                                    <span style="font-size: 1.1em; font-weight: bold; min-width: 60px; text-align: center;">Qty: ${card.quantity || 0}</span>
                                    <button 
                                        class="qty-increase" 
                                        data-card='${JSON.stringify({ cardSet: card.cardSet, cardName: card.cardName, setNumber: card.setNumber, quantity: card.quantity })}'
                                        style="width: 32px; height: 32px; background: #22c55e; color: white; border: none; border-radius: 6px; cursor: pointer; font-size: 1.2em; font-weight: bold;"
                                    >+</button>
                                   </div>`
            }
                        </div>
                    `).join('')}
                </div>
            `;

            // ✅ Add event listeners for +/- buttons
            if (!showQuantityInputs) {
                document.querySelectorAll('.qty-increase').forEach(btn => {
                    btn.addEventListener('click', async (e) => {
                        const button = e.currentTarget as HTMLButtonElement;
                        const cardData = JSON.parse(button.dataset.card!);
                        const newQuantity = cardData.quantity + 1;

                        button.disabled = true;
                        button.textContent = '...';

                        try {
                            const url = API.binder.updateCard(username, binderName, cardData.cardSet, cardData.setNumber, cardData.cardName, newQuantity);
                            await apiCall(url, { method: 'PATCH' });
                            renderCards();
                        } catch (error) {
                            console.error('Error updating quantity:', error);
                            button.disabled = false;
                            button.textContent = '+';
                        }
                    });
                });

                document.querySelectorAll('.qty-decrease').forEach(btn => {
                    btn.addEventListener('click', async (e) => {
                        const button = e.currentTarget as HTMLButtonElement;
                        const cardData = JSON.parse(button.dataset.card!);

                        if (cardData.quantity <= 0) return;

                        const newQuantity = cardData.quantity - 1;

                        button.disabled = true;
                        button.textContent = '...';

                        try {
                            const url = API.binder.updateCard(username, binderName, cardData.cardSet, cardData.setNumber, cardData.cardName, newQuantity);
                            await apiCall(url, { method: 'PATCH' });
                            renderCards();
                        } catch (error) {
                            console.error('Error updating quantity:', error);
                            button.disabled = false;
                            button.textContent = '−';
                        }
                    });
                });
            }
        } catch (error) {
            console.error('Error loading cards:', error);
            cardsDisplay.innerHTML = '<p>Error loading cards. Please try refreshing.</p>';
        }
    }

    renderCards();
}