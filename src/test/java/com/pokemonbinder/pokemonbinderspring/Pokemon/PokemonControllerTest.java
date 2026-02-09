package com.pokemonbinder.pokemonbinderspring.Pokemon;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PokemonController.class)
@ContextConfiguration(classes = {
        PokemonControllerTest.TestConfig.class,
        PokemonControllerTest.TestSecurityConfig.class,
        PokemonController.class
})class PokemonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PokemonService pokemonService;
//might not need
    @BeforeEach
    void setup() {

    }

    @Test
    void listCardEndpoints_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/cards"))
                .andExpect(status().isOk());
    }

    @Test
    void getAllCards_ShouldReturnOk() throws Exception {
        when(pokemonService.getAllCards()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/cards/all"))
                .andExpect(status().isOk());
    }

    @Test
    void getCardBySetAndName_ShouldReturnOk() throws Exception {
        PokemonCard card = new PokemonCard();
        card.setName("Pikachu");
        when(pokemonService.findBySetAndName("Base", "Pikachu")).thenReturn(Optional.of(card));

        mockMvc.perform(get("/cards/set/Base/name/Pikachu"))
                .andExpect(status().isOk());
    }

    @Test
    void addCardJson_ShouldReturnCreated() throws Exception {
        PokemonCard card = new PokemonCard();
        card.setSet("Base");
        card.setName("Pikachu");

        when(pokemonService.cardExists("Base", "Pikachu")).thenReturn(false);
        when(pokemonService.addCard(any(PokemonCard.class))).thenReturn(card);

        mockMvc.perform(post("/cards")
                        .contentType("application/json")
                        .content("{\"set\":\"Base\",\"name\":\"Pikachu\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void deleteCardBySetAndName_ShouldReturnOk() throws Exception {
        when(pokemonService.cardExists("Base", "Pikachu")).thenReturn(true);

        mockMvc.perform(delete("/cards/set/Base/name/Pikachu"))
                .andExpect(status().isOk());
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
    @Configuration
    static class TestConfig {
        @Bean
        public PokemonService pokemonService() {
            return Mockito.mock(PokemonService.class);
        }
    }
}
