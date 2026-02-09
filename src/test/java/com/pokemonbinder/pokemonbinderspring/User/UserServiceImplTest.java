package com.pokemonbinder.pokemonbinderspring.User;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;
import java.util.List;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createUser_ShouldSaveUser() {
        User user = new User();
        user.setName("HSD");

        when(userRepository.save(user)).thenReturn(user);

        User savedUser = userService.createUser(user);

        assertEquals("HSD", savedUser.getName());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void getAllUsers_ShouldReturnList() {
        when(userRepository.findAll()).thenReturn(Collections.emptyList());

        List<User> users = userService.getAllUsers();

        assertTrue(users.isEmpty());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void getUserByUserId_ShouldReturnUser() {
        User user = new User();
        user.setUserId("HSD123");

        when(userRepository.findByUserId("HSD123")).thenReturn(Optional.of(user));

        Optional<User> result = userService.getUserByUserId("HSD123");

        assertTrue(result.isPresent());
        assertEquals("HSD123", result.get().getUserId());
        verify(userRepository, times(1)).findByUserId("HSD123");
    }

    @Test
    void getUserByName_ShouldReturnUser() {
        User user = new User();
        user.setName("HSD");

        when(userRepository.findByName("HSD")).thenReturn(Optional.of(user));

        Optional<User> result = userService.getUserByName("HSD");

        assertTrue(result.isPresent());
        assertEquals("HSD", result.get().getName());
        verify(userRepository, times(1)).findByName("HSD");
    }

    @Test
    void userExists_ShouldReturnTrue() {
        when(userRepository.existsByName("HSD")).thenReturn(true);

        assertTrue(userService.userExists("HSD"));
        verify(userRepository, times(1)).existsByName("HSD");
    }

    @Test
    void deleteByUserId_ShouldDeleteUser() {
        User user = new User();
        user.setUserId("HSD123");

        when(userRepository.findByUserId("HSD123")).thenReturn(Optional.of(user));

        userService.deleteByUserId("HSD123");

        verify(userRepository, times(1)).deleteByUserId("HSD123");
    }

    @Test
    void deleteByUserId_ShouldThrowException() {
        when(userRepository.findByUserId("HSD123")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.deleteByUserId("HSD123"));
    }

    @Test
    void deleteByName_ShouldDeleteUser() {
        User user = new User();
        user.setName("HSD");

        when(userRepository.findByName("HSD")).thenReturn(Optional.of(user));

        userService.deleteByName("HSD");

        verify(userRepository, times(1)).deleteByName("HSD");
    }

    @Test
    void deleteByName_ShouldThrowException() {
        when(userRepository.findByName("HSD")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.deleteByName("HSD"));
    }

    @Test
    void updateUser_ShouldSaveUpdatedUser() {
        User user = new User();
        user.setName("HSD");

        when(userRepository.save(user)).thenReturn(user);

        User updatedUser = userService.updateUser(user);

        assertEquals("HSD", updatedUser.getName());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void getByNameOrThrow_ShouldReturnUser() {
        User user = new User();
        user.setName("HSD");

        when(userRepository.findByName("HSD")).thenReturn(Optional.of(user));

        User result = userService.getByNameOrThrow("HSD");

        assertEquals("HSD", result.getName());
        verify(userRepository, times(1)).findByName("HSD");
    }

    @Test
    void getByNameOrThrow_ShouldThrowException() {
        when(userRepository.findByName("HSD")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> userService.getByNameOrThrow("HSD"));
    }
}
