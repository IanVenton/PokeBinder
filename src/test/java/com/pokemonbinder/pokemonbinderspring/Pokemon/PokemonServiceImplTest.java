package com.pokemonbinder.pokemonbinderspring.Pokemon;

import com.pokemonbinder.pokemonbinderspring.Binder.BinderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PokemonServiceImplTest {

    @Mock
    private PokemonRepository repo;

    @Mock
    private BinderService binderService;

    @InjectMocks
    private PokemonServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    @Test
    void getAllCards_ShouldReturnAll() {
        when(repo.findAll()).thenReturn(List.of(new PokemonCard()));
        List<PokemonCard> result = service.getAllCards();
        assertEquals(1, result.size());
    }
    @Test
    void addCard_ShouldSave() {
        PokemonCard card = new PokemonCard();
        card.setSet("Base"); card.setName("Pikachu");
        when(repo.save(card)).thenReturn(card);
        assertEquals(card, service.addCard(card));
    }
    @Test
    void cardExists_ShouldReturnTrue() {
        when(repo.existsBySetAndName("Base Set", "Pikachu")).thenReturn(true);
        assertTrue(service.cardExists("Base Set", "Pikachu"));
        verify(repo, times(1)).existsBySetAndName("Base Set", "Pikachu");
    }

    @Test
    void addCard_ShouldSaveCard() {
        PokemonCard card = new PokemonCard();
        card.setName("Pikachu");
        card.setSet("Base Set");

        when(repo.save(card)).thenReturn(card);

        PokemonCard saved = service.addCard(card);

        assertEquals("Pikachu", saved.getName());
        verify(repo, times(1)).save(card);
    }

    @Test
    void deleteCard_ShouldDeleteCardAndRemoveFromBinders() {
        doNothing().when(repo).deleteBySetAndName("Base Set", "Pikachu");
        doNothing().when(binderService).removeCardFromAllBinders("Base Set", "Pikachu");

        service.deleteCard("Base Set", "Pikachu");

        verify(repo, times(1)).deleteBySetAndName("Base Set", "Pikachu");
        verify(binderService, times(1)).removeCardFromAllBinders("Base Set", "Pikachu");
    }

    @Test
    void getAllCards_ShouldReturnList() {
        when(repo.findAll()).thenReturn(Collections.emptyList());

        List<PokemonCard> cards = service.getAllCards();

        assertTrue(cards.isEmpty());
        verify(repo, times(1)).findAll();
    }

    @Test
    void searchBySet_ShouldReturnList() {
        when(repo.findBySetContainingIgnoreCase("Base Set")).thenReturn(Collections.emptyList());

        List<PokemonCard> cards = service.searchBySet("Base Set");

        assertTrue(cards.isEmpty());
        verify(repo, times(1)).findBySetContainingIgnoreCase("Base Set");
    }

    @Test
    void findBySetAndName_ShouldReturnCard() {
        PokemonCard card = new PokemonCard();
        card.setName("Pikachu");
        card.setSet("Base Set");

        when(repo.findBySetAndName("Base Set", "Pikachu")).thenReturn(Optional.of(card));

        Optional<PokemonCard> found = service.findBySetAndName("Base Set", "Pikachu");

        assertTrue(found.isPresent());
        assertEquals("Pikachu", found.get().getName());
    }

    @Test
    void searchByName_ShouldReturnList() {
        when(repo.findByNameContainingIgnoreCase("Pikachu")).thenReturn(Collections.emptyList());

        List<PokemonCard> cards = service.searchByName("Pikachu");

        assertTrue(cards.isEmpty());
        verify(repo, times(1)).findByNameContainingIgnoreCase("Pikachu");
    }

    @Test
    void updateCard_ShouldUpdateAndSave() {
        PokemonCard existing = new PokemonCard();
        existing.setSet("Base Set");
        existing.setName("Pikachu");

        PokemonCard updated = new PokemonCard();
        updated.setSet("Base Set");
        updated.setName("Pikachu");
        updated.setHp("60");

        when(repo.findBySetAndName("Base Set", "Pikachu")).thenReturn(Optional.of(existing));
        when(repo.save(any(PokemonCard.class))).thenReturn(existing);

        PokemonCard result = service.updateCard(updated);

        assertNotNull(result);
        assertEquals("60", result.getHp());
        verify(repo, times(1)).save(existing);
    }
    @Test
    void deleteCard_ShouldCallRepoAndBinderService() {
        doNothing().when(repo).deleteBySetAndName("Base", "Pikachu");
        doNothing().when(binderService).removeCardFromAllBinders("Base", "Pikachu");
        service.deleteCard("Base", "Pikachu");
        verify(repo).deleteBySetAndName("Base", "Pikachu");
        verify(binderService).removeCardFromAllBinders("Base", "Pikachu");
    }
    @Test
    void updateCard_ShouldReturnNullWhenNotFound() {
        PokemonCard updated = new PokemonCard();
        updated.setSet("Base"); updated.setName("Pikachu");
        when(repo.findBySetAndName("Base", "Pikachu")).thenReturn(Optional.empty());
        assertNull(service.updateCard(updated));
    }
}
