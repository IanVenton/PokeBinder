// File: src/test/java/com/pokemonbinder/pokemonbinderspring/Binder/BinderControllerTest.java

package com.pokemonbinder.pokemonbinderspring.Binder;

import com.pokemonbinder.pokemonbinderspring.User.User;
import com.pokemonbinder.pokemonbinderspring.User.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BinderController.class)
@ContextConfiguration(classes = {BinderControllerTest.TestConfig.class, BinderController.class})
class BinderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private BinderService binderService;

    @BeforeEach
    void setUp() {}

    @Test
    void listBinderEndpoints_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/binder"))
                .andExpect(status().isOk());
    }

    @Test
    void createBinder_ShouldReturnCreated() throws Exception {
        User user = new User();
        user.setName("HSD");

        when(userService.getUserByName("HSD")).thenReturn(Optional.of(user));
        doNothing().when(binderService).createBinder(any(), any());

        mockMvc.perform(post("/binder/create?user=HSD&binderName=Binder1"))
                .andExpect(status().isCreated());
    }

    @Test
    void createBinder_BinderAlreadyExists_ShouldReturnConflict() throws Exception {
        User user = new User();
        user.setName("HSD");

        when(userService.getUserByName("HSD")).thenReturn(Optional.of(user));
        doThrow(new IllegalStateException()).when(binderService).createBinder(any(), any());

        mockMvc.perform(post("/binder/create?user=HSD&binderName=Binder1"))
                .andExpect(status().isConflict());
    }

    @Test
    void createBinder_UserNotFound_ShouldReturnNotFound() throws Exception {
        when(userService.getUserByName(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(post("/binder/create?user=HSD&binderName=Binder1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteBinder_ShouldReturnOk() throws Exception {
        when(userService.getUserByName("HSD")).thenReturn(Optional.of(new User()));

        mockMvc.perform(delete("/binder/delete?user=HSD&binderName=Binder1"))
                .andExpect(status().isOk());
    }
    @Test
    void getBinderContents_ShouldReturnEmptyMessage() throws Exception {
        when(userService.getUserByName("Ash")).thenReturn(Optional.of(new User()));
        when(binderService.getBinderByName("Ash", "EmptyBinder")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/binder/Ash/EmptyBinder"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("This binder is empty")));
    }

    @Test
    void deleteBinder_UserNotFound_ShouldReturnNotFound() throws Exception {
        when(userService.getUserByName("HSD")).thenReturn(Optional.empty());

        mockMvc.perform(delete("/binder/delete?user=HSD&binderName=Binder1"))
                .andExpect(status().isNotFound());
    }
    @Test
    void addCardToBinderPath_ShouldReturnNotFound_WhenUserMissing() throws Exception {
        when(userService.getUserByName("Ash")).thenReturn(Optional.empty());
        mockMvc.perform(put("/binder/Ash/Binder1/add/Pikachu/Base"))
                .andExpect(status().isNotFound());
    }
    @Test
    void patchCardQuantity_ShouldReturnNotFound_WhenUserMissing() throws Exception {
        when(userService.getUserByName("Ash")).thenReturn(Optional.empty());
        mockMvc.perform(patch("/binder/update-card")
                        .param("user", "Ash")
                        .param("cardSet", "Base")
                        .param("cardName", "Pikachu")
                        .param("setNumber", "001")
                        .param("quantity", "5")
                        .param("binderName", "Binder1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllUserBinders_ShouldReturnOk() throws Exception {
        when(binderService.getAllBinders()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/binder/all"))
                .andExpect(status().isOk());
    }

    @Test
    void addCardToBinderPath_ShouldReturnOk() throws Exception {
        when(userService.getUserByName("HSD")).thenReturn(Optional.of(new User()));

        mockMvc.perform(put("/binder/HSD/Binder1/add/Pikachu/Base"))
                .andExpect(status().isOk());
    }

    @Test
    void patchCardQuantity_ShouldReturnOk() throws Exception {
        when(userService.getUserByName("HSD")).thenReturn(Optional.of(new User()));

        mockMvc.perform(patch("/binder/update-card")
                        .param("user", "HSD")
                        .param("cardSet", "Base")
                        .param("cardName", "Pikachu")
                        .param("setNumber", "001")
                        .param("quantity", "5")
                        .param("binderName", "Binder1"))
                .andExpect(status().isOk());
    }

    @Test
    void renameBinder_ShouldReturnOk() throws Exception {
        when(userService.getUserByName("HSD")).thenReturn(Optional.of(new User()));

        mockMvc.perform(put("/binder/rename")
                        .param("user", "HSD")
                        .param("oldName", "OldBinder")
                        .param("newName", "NewBinder"))
                .andExpect(status().isOk());
    }

    @Test
    void removeCardFromBinder_ShouldReturnOk() throws Exception {
        when(userService.getUserByName("HSD")).thenReturn(Optional.of(new User()));

        mockMvc.perform(delete("/binder/remove-card")
                        .param("user", "HSD")
                        .param("binderName", "Binder1")
                        .param("cardSet", "Base")
                        .param("cardName", "Pikachu")
                        .param("setNumber", "001"))
                .andExpect(status().isOk());
    }

    @Test
    void getBinderNames_ShouldReturnOk() throws Exception {
        when(userService.getUserByName("HSD")).thenReturn(Optional.of(new User()));
        when(binderService.getBinderNamesForUser("HSD")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/binder/HSD"))
                .andExpect(status().isOk());
    }

    @Test
    void getBinderContents_ShouldReturnOk() throws Exception {
        when(userService.getUserByName("HSD")).thenReturn(Optional.of(new User()));
        when(binderService.getBinderByName("HSD", "Binder1")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/binder/HSD/Binder1"))
                .andExpect(status().isOk());
    }

    @Test
    void searchCardsByName_ShouldReturnOk() throws Exception {
        when(userService.getUserByName("HSD")).thenReturn(Optional.of(new User()));
        when(binderService.searchCardsByName("HSD", "Pikachu")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/binder/HSD/cards/search")
                        .param("cardName", "Pikachu"))
                .andExpect(status().isOk());
    }

    @Test
    void searchBindersByName_ShouldReturnOk() throws Exception {
        when(userService.getUserByName("HSD")).thenReturn(Optional.of(new User()));
        when(binderService.searchBindersByName("HSD", "Binder1")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/binder/HSD/binders/search")
                        .param("binderName", "Binder1"))
                .andExpect(status().isOk());
    }

    @Configuration
    static class TestConfig {
        @Bean
        public UserService userService() {
            return mock(UserService.class);
        }
        @Configuration
        static class TestSecurityConfig {
            @Bean
            public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
                http.csrf(csrf -> csrf.disable())
                        .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
                return http.build();
            }
        }
        @Bean
        public BinderService binderService() {
            return mock(BinderService.class);
        }
    }
}
