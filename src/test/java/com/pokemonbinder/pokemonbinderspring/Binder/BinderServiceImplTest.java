package com.pokemonbinder.pokemonbinderspring.Binder;

import com.pokemonbinder.pokemonbinderspring.Pokemon.PokemonCard;
import com.pokemonbinder.pokemonbinderspring.Pokemon.PokemonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BinderServiceImplTest {

    @Mock
    private BinderRepository binderRepo;

    @Mock
    private PokemonRepository pokemonRepo;

    @InjectMocks
    private BinderServiceImpl binderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createBinder_ShouldCreateNewBinder() {
        when(binderRepo.findByUserAndBinderName("user", "binder")).thenReturn(Collections.emptyList());
        binderService.createBinder("user", "binder");
        verify(binderRepo, times(1)).save(any(UserBinder.class));
    }

    @Test
    void createBinder_ShouldThrowWhenBinderExists() {
        when(binderRepo.findByUserAndBinderName("user", "binder")).thenReturn(List.of(new UserBinder()));
        assertThrows(IllegalStateException.class, () -> binderService.createBinder("user", "binder"));
    }

    @Test
    void addCardToBinder_ShouldAddNewCard() {
        when(binderRepo.findByUserAndBinderName("user", "binder")).thenReturn(List.of(new UserBinder()));
        PokemonCard card = new PokemonCard();
        card.setSetNumber("001");
        when(pokemonRepo.findBySetAndName("set", "name")).thenReturn(Optional.of(card));
        binderService.addCardToBinder("user", "set", "name", 1, "binder");
        verify(binderRepo, times(1)).save(any(UserBinder.class));
    }

    @Test
    void addCardToBinder_ShouldThrowWhenBinderNotFound() {
        when(binderRepo.findByUserAndBinderName("user", "binder")).thenReturn(Collections.emptyList());
        assertThrows(IllegalStateException.class, () -> binderService.addCardToBinder("user", "set", "name", 1, "binder"));
    }
    @Test
    void addCardToBinder_ShouldIncreaseQuantityIfExists() {
        UserBinder existing = new UserBinder();
        existing.setCardSet("set");
        existing.setSetNumber("001");
        existing.setCardName("name");
        existing.setQuantity(2);

        PokemonCard card = new PokemonCard();
        card.setSetNumber("001");

        when(binderRepo.findByUserAndBinderName("user", "binder")).thenReturn(List.of(existing));
        when(pokemonRepo.findBySetAndName("set", "name")).thenReturn(Optional.of(card));

        binderService.addCardToBinder("user", "set", "name", 3, "binder");

        assertEquals(5, existing.getQuantity());
        verify(binderRepo, times(1)).save(existing);
    }
    @Test
    void addCardToBinder_ShouldThrowWhenCardNotFound() {
        when(binderRepo.findByUserAndBinderName("user", "binder")).thenReturn(List.of(new UserBinder()));
        when(pokemonRepo.findBySetAndName("set", "name")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> binderService.addCardToBinder("user", "set", "name", 1, "binder"));
    }

    @Test
    void renameBinder_ShouldRename() {
        UserBinder binder = new UserBinder();
        binder.setBinderName("old");
        when(binderRepo.findByUserAndBinderName("user", "old")).thenReturn(List.of(binder));
        binderService.renameBinder("user", "old", "new");
        assertEquals("new", binder.getBinderName());
        verify(binderRepo, times(1)).saveAll(anyList());
    }

    @Test
    void renameBinder_ShouldThrowWhenNotFound() {
        when(binderRepo.findByUserAndBinderName("user", "old")).thenReturn(Collections.emptyList());
        assertThrows(IllegalArgumentException.class, () -> binderService.renameBinder("user", "old", "new"));
    }

    @Test
    void renameBinderOwner_ShouldRenameAllBinders() {
        UserBinder binder = new UserBinder();
        binder.setUser("old");
        when(binderRepo.findByUser("old")).thenReturn(List.of(binder));
        binderService.renameBinderOwner("old", "new");
        assertEquals("new", binder.getUser());
        verify(binderRepo, times(1)).saveAll(anyList());
    }

    @Test
    void deleteBinder_ShouldDelete() {
        binderService.deleteBinder("user", "binder");
        verify(binderRepo, times(1)).deleteByUserAndBinderName("user", "binder");
    }

    @Test
    void removeCardFromBinder_ShouldDelete() {
        binderService.removeCardFromBinder("user", "binder", "set", "001", "name");
        verify(binderRepo, times(1)).deleteByUserAndBinderNameAndCardSetAndSetNumberAndCardName("user", "binder", "set", "001", "name");
    }

    @Test
    void getBinder_ShouldCallFind() {
        binderService.getBinder("user");
        verify(binderRepo, times(1)).findByUser("user");
    }

    @Test
    void getAllBinders_ShouldCallFindAll() {
        binderService.getAllBinders();
        verify(binderRepo, times(1)).findAll();
    }

    @Test
    void getBinderNamesForUser_ShouldCallFindDistinct() {
        binderService.getBinderNamesForUser("user");
        verify(binderRepo, times(1)).findDistinctBinderNamesByUser("user");
    }

    @Test
    void searchCardsByName_ShouldCallFind() {
        binderService.searchCardsByName("user", "name");
        verify(binderRepo, times(1)).findByUserAndCardNameContainingIgnoreCase("user", "name");
    }

    @Test
    void searchBindersByName_ShouldCallFind() {
        binderService.searchBindersByName("user", "binder");
        verify(binderRepo, times(1)).findByUserAndBinderNameContainingIgnoreCase("user", "binder");
    }

    @Test
    void updateCardQuantity_ShouldUpdate() {
        UserBinder binder = new UserBinder();
        binder.setCardSet("set");
        binder.setSetNumber("001");
        binder.setCardName("name");
        when(binderRepo.findByUserAndBinderName("user", "binder")).thenReturn(List.of(binder));
        binderService.updateCardQuantity("user", "set", "001", "name", 5, "binder");
        assertEquals(5, binder.getQuantity());
        verify(binderRepo, times(1)).save(any(UserBinder.class));
    }

    @Test
    void cardExistsInMaster_ShouldReturnTrue() {
        when(pokemonRepo.existsBySetAndSetNumberAndName("set", "setNumber", "name")).thenReturn(true);
        assertTrue(binderService.cardExistsInMaster("set", "setNumber", "name"));
    }

    @Test
    void updateCardQuantity_NoMatch_DoesNothing() {
        when(binderRepo.findByUserAndBinderName("Ash", "Binder1")).thenReturn(Collections.emptyList());
        binderService.updateCardQuantity("Ash", "Base", "001", "Pikachu", 5, "Binder1");
        verify(binderRepo, never()).save(any());
    }

    @Test
    void removeCardFromAllBinders_ShouldDeleteCorrectCards() {
        UserBinder binder = new UserBinder();
        binder.setCardName("Pikachu");
        binder.setCardSet("Base Set");
        when(binderRepo.findAll()).thenReturn(List.of(binder));
        binderService.removeCardFromAllBinders("Base Set", "Pikachu");
        verify(binderRepo, times(1)).delete(any(UserBinder.class));
    }
}
