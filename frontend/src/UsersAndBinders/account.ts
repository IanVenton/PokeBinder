// src/UsersAndBinders/account.ts
import { API, apiCall } from '../config/api';
import { logout } from '../auth/authService';

export async function renderAccount(username: string) {
    const app = document.querySelector<HTMLDivElement>('#app')!;
    app.innerHTML = `
    <div class="dashboard">
      <div class="banner"></div>
      <div class="profile-section">
        <img class="profile-pic" src="/src/Images/Aipom.png" alt="Profile Picture" /> 
      </div>
      
      <div class="dashboard-main">
        <!-- Bookshelf Section -->
        <div class="bookshelf-section">
          <h2 style="margin-bottom: 1.5rem; color: #fff;">My Binders</h2>
          <div class="bookshelf" id="bookshelf">
            <div class="shelf-loading">Loading binders...</div>
          </div>
        </div>

        <!-- Side Panel for Actions -->
        <div class="side-panel">
          <div class="panel">
            <h3>New Binder</h3>
            <input type="text" id="newBinderName" placeholder="Binder name" maxlength="20" />
            <select id="binderColor" style="padding: 0.5rem; border-radius: 8px; background: #2a2a2a; border: 1px solid #555; color: white; margin-top: 0.5rem;">
              <option value="#ef4444">Red</option>
              <option value="#3b82f6">Blue</option>
              <option value="#22c55e">Green</option>
              <option value="#eab308">Yellow</option>
              <option value="#a855f7">Purple</option>
              <option value="#ec4899">Pink</option>
              <option value="#14b8a6">Teal</option>
              <option value="#f97316">Orange</option>
            </select>
            <button id="submitBinderBtn">Add Binder</button>
            <p id="binderCreateStatus"></p>
          </div>

          <div class="panel">
            <h3>Manage Binders</h3>
            <select id="binderSelect" style="padding: 0.5rem; border-radius: 8px; background: #2a2a2a; border: 1px solid #555; color: white; width: 100%; margin-bottom: 0.5rem;">
              <option value="">Select a binder...</option>
            </select>
            <button id="renameBinderBtn" style="width: 100%; margin-bottom: 0.5rem; background: #3b82f6;">Rename</button>
            <button id="changeColorBtn" style="width: 100%; margin-bottom: 0.5rem; background: #a855f7;">Change Color</button>
            <button id="deleteBinderBtn" style="width: 100%; background: #ef4444;">Delete</button>
          </div>
          
          <div class="panel">
            <div class="panel-header">
              <h3>Pokémon Database</h3>
              <button class="gear" id="accountSettingsBtn" title="Settings">⚙️</button>
            </div>
            <button id="browseCardsBtn">Browse Cards</button>
          </div>

          <button id="logoutBtn" style="margin-top: 1rem;">Logout</button>
        </div>
      </div>
    </div>

    <style>
      .dashboard-main {
        display: grid;
        grid-template-columns: 1fr 350px;
        gap: 2rem;
        margin-top: 2rem;
        align-items: start;
      }

      .bookshelf-section {
        background: #1e1e1e;
        border-radius: 12px;
        padding: 2rem;
        min-height: 600px;
        max-width: 100%;
      }

      .bookshelf {
        display: flex;
        flex-wrap: wrap;
        gap: 1rem;
        align-items: flex-end;
        justify-content: flex-start;
        min-height: 500px;
        max-width: 800px;
        padding: 2rem;
        background: 
          linear-gradient(180deg, rgba(0,0,0,0.1) 0%, transparent 10%),
          linear-gradient(90deg, 
            #3d2817 0%, 
            #5a3d2a 15%, 
            #4a3220 30%, 
            #5a3d2a 45%, 
            #3d2817 60%, 
            #5a3d2a 75%, 
            #4a3220 90%, 
            #5a3d2a 100%
          );
        border-radius: 8px;
        position: relative;
        box-shadow: 
          inset 0 2px 8px rgba(0,0,0,0.3),
          inset 0 -2px 4px rgba(255,255,255,0.1);
      }

      /* Wooden shelf boards */
      .bookshelf::before {
        content: '';
        position: absolute;
        bottom: 0;
        left: 0;
        right: 0;
        height: 12px;
        background: linear-gradient(180deg, #8b4513 0%, #6b3410 50%, #4a2810 100%);
        border-radius: 0 0 8px 8px;
        box-shadow: 
          0 2px 4px rgba(0,0,0,0.4),
          inset 0 1px 0 rgba(255,255,255,0.2);
      }

      /* Top shelf board */
      .bookshelf::after {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        height: 8px;
        background: linear-gradient(180deg, #8b4513 0%, #6b3410 100%);
        border-radius: 8px 8px 0 0;
        box-shadow: inset 0 -1px 2px rgba(0,0,0,0.3);
      }

      .binder-spine {
        width: 80px;
        height: 250px;
        border-radius: 4px 0 0 4px;
        cursor: pointer;
        transition: all 0.3s ease;
        position: relative;
        box-shadow: 
          -2px 0 4px rgba(0,0,0,0.2),
          2px 2px 8px rgba(0,0,0,0.4),
          inset -2px 0 3px rgba(0,0,0,0.3),
          inset 1px 0 2px rgba(255,255,255,0.2);
        display: flex;
        align-items: center;
        justify-content: center;
        writing-mode: vertical-rl;
        text-orientation: mixed;
        font-weight: bold;
        color: white;
        text-shadow: 1px 1px 2px rgba(0,0,0,0.7);
        padding: 1rem 0.5rem;
        overflow: hidden;
        border-left: 3px solid rgba(0,0,0,0.3);
        border-right: 1px solid rgba(255,255,255,0.1);
      }

      .binder-spine::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: linear-gradient(90deg, 
          rgba(0,0,0,0.3) 0%, 
          transparent 5%, 
          transparent 50%,
          rgba(255,255,255,0.1) 55%,
          transparent 60%,
          transparent 95%, 
          rgba(0,0,0,0.2) 100%
        );
        pointer-events: none;
      }

      /* Book spine texture line */
      .binder-spine::after {
        content: '';
        position: absolute;
        top: 10%;
        bottom: 10%;
        left: 8px;
        width: 2px;
        background: linear-gradient(180deg,
          transparent 0%,
          rgba(0,0,0,0.2) 10%,
          rgba(0,0,0,0.2) 90%,
          transparent 100%
        );
        pointer-events: none;
      }

      .binder-menu-icon {
        position: absolute;
        top: 8px;
        right: 8px;
        width: 24px;
        height: 24px;
        background: rgba(0,0,0,0.5);
        border: none;
        border-radius: 50%;
        color: white;
        font-size: 1.2em;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        z-index: 10;
        transition: background 0.2s;
        writing-mode: horizontal-tb;
        padding: 0;
      }

      .binder-menu-icon:hover {
        background: rgba(0,0,0,0.8);
      }

      .binder-spine::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: linear-gradient(90deg, 
          rgba(255,255,255,0.1) 0%, 
          transparent 30%, 
          transparent 70%, 
          rgba(0,0,0,0.2) 100%
        );
        pointer-events: none;
      }

      .binder-spine:hover {
        transform: translateY(-10px) scale(1.05);
        box-shadow: 4px 4px 16px rgba(0,0,0,0.5);
        z-index: 10;
      }

      .binder-spine .card-count {
        position: absolute;
        bottom: 8px;
        left: 50%;
        transform: translateX(-50%) rotate(-90deg);
        background: rgba(0,0,0,0.6);
        padding: 2px 8px;
        border-radius: 12px;
        font-size: 0.75em;
        white-space: nowrap;
      }

      .pokemon-decoration {
        width: 60px;
        height: 60px;
        opacity: 0.3;
        align-self: flex-end;
        margin: 0 1rem;
      }

      .side-panel {
        display: flex;
        flex-direction: column;
        gap: 1rem;
      }

      .shelf-loading {
        text-align: center;
        padding: 2rem;
        color: #aaa;
      }

      @media (max-width: 1024px) {
        .dashboard-main {
          grid-template-columns: 1fr;
        }
        
        .binder-spine {
          width: 70px;
          height: 220px;
        }
      }
    </style>
  `;

    const bookshelf = document.getElementById('bookshelf')!;
    const statusEl = document.getElementById('binderCreateStatus')!;

    // Color palette for binders
    const binderColors = ['#ef4444', '#3b82f6', '#22c55e', '#eab308', '#a855f7', '#ec4899', '#14b8a6', '#f97316'];
    const usedColors = new Map<string, string>();

    const fetchBinders = async () => {
        try {
            const res = await apiCall(API.binder.list(username));
            if (!res.ok) throw new Error('Failed to fetch binders');
            const binders = await res.json();

            if (!binders.length) {
                bookshelf.innerHTML = `
                    <div style="text-align: center; padding: 3rem; color: #aaa; width: 100%;">
                        <p style="font-size: 1.2em; margin-bottom: 1rem;">📚 Your bookshelf is empty!</p>
                        <p>Create your first binder to get started.</p>
                    </div>
                `;
                return;
            }

            // Assign colors to binders (persist colors)
            binders.forEach((binder: any, index: number) => {
                if (!usedColors.has(binder.binderName)) {
                    const colorIndex = index % binderColors.length;
                    usedColors.set(binder.binderName, binderColors[colorIndex]!);
                }
            });

            // Create binder spines
            let bindersHTML = binders.map((b: any) => {
                const color = usedColors.get(b.binderName) || binderColors[0]!;
                return `
                    <div class="binder-spine" 
                         data-binder="${b.binderName}" 
                         style="background: ${color};"
                         title="Click to open ${b.binderName}">
                        <span>${b.binderName}</span>
                        <span class="card-count">${b.cardCount || 0} cards</span>
                    </div>
                `;
            }).join('');

            // Add some decorative Pokémon (optional - remove if you don't have images)
            const decorations = `
                <img src="/src/Images/Psy.png" class="pokemon-decoration" alt="Psyduck" onerror="this.style.display='none'" />
                <img src="/src/Images/Aipom.png" class="pokemon-decoration" alt="Aipom" onerror="this.style.display='none'" />
            `;

            bookshelf.innerHTML = bindersHTML + decorations;

            // Populate the manage binders dropdown
            const binderSelect = document.getElementById('binderSelect') as HTMLSelectElement;
            binderSelect.innerHTML = '<option value="">Select a binder...</option>' +
                binders.map((b: any) => `<option value="${b.binderName}">${b.binderName}</option>`).join('');

            // Add click handlers for binder spines - click to open binder
            document.querySelectorAll('.binder-spine').forEach(spine => {
                spine.addEventListener('click', () => {
                    const binderName = (spine as HTMLElement).dataset.binder!;
                    location.href = `/${username}/${encodeURIComponent(binderName)}`;
                });
            });

        } catch (err) {
            console.error(err);
            bookshelf.innerHTML = '<p style="color: #ef4444;">Failed to load binders. Please try refreshing.</p>';
        }
    };

    const submitBinder = async () => {
        const input = document.getElementById('newBinderName') as HTMLInputElement;
        const colorSelect = document.getElementById('binderColor') as HTMLSelectElement;
        const binderName = input.value.trim();
        const selectedColor = colorSelect.value;

        if (!binderName) {
            statusEl.textContent = 'Binder name required.';
            return;
        }

        try {
            const res = await apiCall(API.binder.create(username, binderName), {
                method: 'POST',
                body: JSON.stringify({
                    user: username,
                    binderName: binderName
                })
            });

            const msg = await res.json();
            if (!res.ok) {
                statusEl.textContent = msg.error || 'Failed to create binder';
            } else {
                statusEl.textContent = 'Binder created!';
                statusEl.style.color = '#22c55e';
                usedColors.set(binderName, selectedColor);
                input.value = '';
                await fetchBinders();
                setTimeout(() => {
                    statusEl.textContent = '';
                    statusEl.style.color = '';
                }, 2000);
            }
        } catch (err) {
            console.error('Create error:', err);
            statusEl.textContent = 'Server error.';
        }
    };

    fetchBinders();

    // Handle Rename Binder button
    document.getElementById('renameBinderBtn')!.addEventListener('click', async () => {
        const binderSelect = document.getElementById('binderSelect') as HTMLSelectElement;
        const selectedBinder = binderSelect.value;

        if (!selectedBinder) {
            alert('Please select a binder first.');
            return;
        }

        const newName = prompt('Enter new binder name:', selectedBinder);
        if (!newName || newName === selectedBinder) return;

        try {
            const res = await apiCall(API.binder.rename(username, selectedBinder, newName), {
                method: 'PUT',
                body: JSON.stringify({
                    user: username,
                    oldBinderName: selectedBinder,
                    newBinderName: newName
                })
            });

            if (res.ok) {
                const oldColor = usedColors.get(selectedBinder);
                if (oldColor) {
                    usedColors.delete(selectedBinder);
                    usedColors.set(newName, oldColor);
                }
                await fetchBinders();
            } else {
                const msg = await res.json();
                alert(msg.error || 'Rename failed.');
            }
        } catch (err) {
            console.error('Rename error:', err);
            alert('Failed to rename binder');
        }
    });

    // Handle Change Color button
    document.getElementById('changeColorBtn')!.addEventListener('click', () => {
        const binderSelect = document.getElementById('binderSelect') as HTMLSelectElement;
        const selectedBinder = binderSelect.value;

        if (!selectedBinder) {
            alert('Please select a binder first.');
            return;
        }

        // Create color picker modal
        const modal = document.createElement('div');
        modal.style.cssText = `
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background: rgba(0,0,0,0.7);
            display: flex;
            align-items: center;
            justify-content: center;
            z-index: 1000;
        `;

        const colorPicker = document.createElement('div');
        colorPicker.style.cssText = `
            background: #1e1e1e;
            padding: 2rem;
            border-radius: 12px;
            border: 1px solid #555;
        `;

        colorPicker.innerHTML = `
            <h3 style="margin: 0 0 1rem 0; color: white;">Choose a color for "${selectedBinder}"</h3>
            <div style="display: grid; grid-template-columns: repeat(4, 1fr); gap: 1rem; margin-bottom: 1rem;">
                ${binderColors.map(color => `
                    <button 
                        class="color-option" 
                        data-color="${color}"
                        style="
                            width: 60px;
                            height: 60px;
                            background: ${color};
                            border: 3px solid ${usedColors.get(selectedBinder) === color ? 'white' : 'transparent'};
                            border-radius: 8px;
                            cursor: pointer;
                            transition: transform 0.2s, border 0.2s;
                        "
                        onmouseover="this.style.transform='scale(1.1)'"
                        onmouseout="this.style.transform='scale(1)'"
                    ></button>
                `).join('')}
            </div>
            <button 
                id="cancelColorPicker"
                style="
                    width: 100%;
                    padding: 0.75rem;
                    background: #555;
                    color: white;
                    border: none;
                    border-radius: 8px;
                    cursor: pointer;
                "
            >Cancel</button>
        `;

        modal.appendChild(colorPicker);
        document.body.appendChild(modal);

        // Handle color selection
        modal.querySelectorAll('.color-option').forEach(colorBtn => {
            colorBtn.addEventListener('click', () => {
                const newColor = (colorBtn as HTMLElement).dataset.color!;
                usedColors.set(selectedBinder, newColor);
                document.body.removeChild(modal);
                fetchBinders();
            });
        });

        // Handle cancel
        modal.querySelector('#cancelColorPicker')?.addEventListener('click', () => {
            document.body.removeChild(modal);
        });

        // Close on backdrop click
        modal.addEventListener('click', (e) => {
            if (e.target === modal) {
                document.body.removeChild(modal);
            }
        });
    });

    // Handle Delete Binder button
    document.getElementById('deleteBinderBtn')!.addEventListener('click', async () => {
        const binderSelect = document.getElementById('binderSelect') as HTMLSelectElement;
        const selectedBinder = binderSelect.value;

        if (!selectedBinder) {
            alert('Please select a binder first.');
            return;
        }

        if (!confirm(`Delete binder '${selectedBinder}'? This cannot be undone.`)) return;

        try {
            const res = await apiCall(API.binder.delete(username, selectedBinder), {
                method: 'DELETE'
            });

            if (res.ok) {
                usedColors.delete(selectedBinder);
                await fetchBinders();
            } else {
                const msg = await res.json();
                alert(msg.error || 'Delete failed.');
            }
        } catch (err) {
            console.error('Delete error:', err);
            alert('Failed to delete binder');
        }
    });

    document.getElementById('submitBinderBtn')!.addEventListener('click', submitBinder);
    (document.getElementById('newBinderName') as HTMLInputElement).addEventListener('keydown', e => {
        if (e.key === 'Enter') submitBinder();
    });

    document.getElementById('browseCardsBtn')!.addEventListener('click', () => {
        history.pushState({}, '', '/cards');
        import('../PokemonCard/pokemonCard').then(mod => mod.renderCardSetsPage());
    });

    document.getElementById('accountSettingsBtn')!.addEventListener('click', () => {
        history.pushState({}, '', `/settings/${username}`);
        import('./accountSettings').then(mod => mod.renderAccountSettings(username));
    });

    document.getElementById('logoutBtn')!.addEventListener('click', async () => {
        const success = await logout();
        if (success) {
            window.location.href = '/';
        } else {
            alert('Logout failed. Please try again.');
        }
    });
}