package com.pokemonbinder.pokemonbinderspring.User;

import com.pokemonbinder.pokemonbinderspring.Binder.BinderService;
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

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@ContextConfiguration(classes = {
        UserControllerTest.TestConfig.class,
        UserControllerTest.TestSecurityConfig.class,
        UserController.class
})class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @BeforeEach
    void setup() {

    }

    @Test
    void listUserEndpoints_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/users"))
                .andExpect(status().isOk());
    }

    @Test
    void getAllUsers_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/users/all"))
                .andExpect(status().isOk());
    }

    @Test
    void getUserByName_ShouldReturnOk() throws Exception {
        Mockito.when(userService.getUserByName("HSD")).thenReturn(Optional.of(new User()));
        mockMvc.perform(get("/users/name/HSD"))
                .andExpect(status().isOk());
    }

    @Test
    void getUserByUserId_ShouldReturnOk() throws Exception {
        User user = new User();
        user.setId(12);
        user.setUserId("userId123");

        Mockito.when(userService.getUserByUserId("userId123")).thenReturn(Optional.of(user));

        mockMvc.perform(get("/users/userid/userId123"))
                .andExpect(status().isOk());
    }

    @Test
    void createUser_ShouldReturnCreated() throws Exception {
        User user = new User();
        user.setId(12);
        user.setName("HSD");
        user.setUserId("1234");

        Mockito.when(userService.userExists("HSD")).thenReturn(false);
        Mockito.when(userService.createUser(any(User.class))).thenReturn(user);

        mockMvc.perform(post("/users")
                        .contentType("application/json")
                        .content("{\"name\":\"HSD\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void addUserByQuery_ShouldReturnCreated() throws Exception {
        User user = new User();
        user.setId(12);
        user.setName("HSD");
        user.setUserId("1234");

        Mockito.when(userService.userExists("HSD")).thenReturn(false);
        Mockito.when(userService.createUser(any(User.class))).thenReturn(user);

        mockMvc.perform(post("/users/add")
                        .param("name", "HSD")
                        .param("userId", "1234"))
                .andExpect(status().isCreated());
    }

    @Test
    void updateUserViaParams_ShouldReturnOk() throws Exception {
        User user = new User();
        user.setName("HSD");
        user.setUserId("oldId");

        Mockito.when(userService.getByNameOrThrow("HSD")).thenReturn(user);
        Mockito.when(userService.updateUser(any(User.class))).thenReturn(user);

        mockMvc.perform(put("/users/edit")
                        .param("name", "HSD")
                        .param("userId", "newUserId123"))
                .andExpect(status().isOk());
    }

    @Test
    void updateUserViaJson_ShouldReturnOk() throws Exception {
        User user = new User();
        user.setName("HSD");

        Mockito.when(userService.updateUser(any(User.class))).thenReturn(user);

        mockMvc.perform(put("/users")
                        .contentType("application/json")
                        .content("{\"name\":\"HSD\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void renameUser_ShouldReturnOk() throws Exception {
        User user = new User();
        user.setName("HSD");

        Mockito.when(userService.getUserByName("HSD")).thenReturn(Optional.of(user));
        Mockito.when(userService.userExists("NewHSD")).thenReturn(false);
        Mockito.when(userService.updateUser(any(User.class))).thenReturn(user);

        mockMvc.perform(put("/users/rename")
                        .param("oldName", "HSD")
                        .param("newName", "NewHSD"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteUserByUserId_ShouldReturnOk() throws Exception {
        Mockito.when(userService.getUserByUserId("userId123")).thenReturn(Optional.of(new User()));

        mockMvc.perform(delete("/users/userid/userId123"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteUserByName_ShouldReturnOk() throws Exception {
        Mockito.when(userService.getUserByName("HSD")).thenReturn(Optional.of(new User()));

        mockMvc.perform(delete("/users/name/HSD"))
                .andExpect(status().isOk());
    }
    @Test
    void renameUser_ShouldReturnBadRequest_WhenNewNameEmpty() throws Exception {
        mockMvc.perform(put("/users/rename")
                        .param("oldName", "HSD")
                        .param("newName", ""))
                .andExpect(status().isBadRequest());
    }
    @Test
    void deleteUserByName_ShouldReturnNotFound() throws Exception {
        Mockito.when(userService.getUserByName("HSD")).thenReturn(Optional.empty());
        mockMvc.perform(delete("/users/name/HSD"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUserByUserId_ShouldReturnNotFound() throws Exception {
        Mockito.when(userService.getUserByUserId("id")).thenReturn(Optional.empty());
        mockMvc.perform(delete("/users/userid/id"))
                .andExpect(status().isNotFound());
    }
    @Test
    void renameUser_ShouldReturnNotFound_WhenOldNameMissing() throws Exception {
        Mockito.when(userService.getUserByName("HSD")).thenReturn(Optional.empty());
        mockMvc.perform(put("/users/rename")
                        .param("oldName", "HSD")
                        .param("newName", "NewHSD"))
                .andExpect(status().isNotFound());
    }
    @Test
    void renameUser_ShouldReturnConflict_WhenNewNameExists() throws Exception {
        Mockito.when(userService.userExists("NewHSD")).thenReturn(true);
        mockMvc.perform(put("/users/rename")
                        .param("oldName", "HSD")
                        .param("newName", "NewHSD"))
                .andExpect(status().isConflict());
    }
    @Test
    void createUser_ShouldReturnConflict_WhenExists() throws Exception {
        Mockito.when(userService.userExists("HSD")).thenReturn(true);
        mockMvc.perform(post("/users")
                        .contentType("application/json")
                        .content("{\"name\":\"HSD\"}"))
                .andExpect(status().isConflict());
    }
    @Test
    void createUser_ShouldReturnBadRequest_WhenNameTooLong() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType("application/json")
                        .content("{\"name\":\"thisiswaytoolongforthename\"}"))
                .andExpect(status().isBadRequest());
    }
    @Test
    void createUser_ShouldReturnBadRequest_WhenNameMissing() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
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
        public UserService userService() {
            return Mockito.mock(UserService.class);
        }

        @Bean
        public BinderService binderService() {
            return Mockito.mock(BinderService.class);
        }
    }
}
