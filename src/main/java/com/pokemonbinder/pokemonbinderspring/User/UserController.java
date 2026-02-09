package com.pokemonbinder.pokemonbinderspring.User;

import com.pokemonbinder.pokemonbinderspring.Binder.BinderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final BinderService binderService;

    public UserController(UserService userService, BinderService binderService) {
        this.userService = userService;
        this.binderService = binderService;
    }

    @GetMapping
    public ResponseEntity<List<String>> listUserEndpoints() {
        log.info("Listing all user-related endpoints");
        return ResponseEntity.ok(List.of(
                "GET    /users/all                             → List all users",
                "GET    /users/userid/{userId}                 → Get user by userId",
                "GET    /users/name/{name}                     → Get user by name",
                "POST   /users                                 → Create user via JSON body",
                "POST   /users/add?name=NAME&userId=ID         → Create user via query params",
                "PUT    /users/edit?name=NAME&userId=NEW_ID    → Update userId via params",
                "PUT    /users/rename?oldName=OLD&newName=NEW  → Rename user by name",
                "PUT    /users                                 → Update user via JSON body",
                "DELETE /users/userid/{userId}                 → Delete user by userId",
                "DELETE /users/name/{name}                     → Delete user by name"
        ));
    }

    @GetMapping("/all")
    public List<User> getAllUsers() {
        log.info("Fetching all users");
        return userService.getAllUsers();
    }

    @GetMapping("/userid/{userId}")
    public ResponseEntity<User> getUserByUserId(@PathVariable String userId) {
        log.info("Fetching user by userId={}", userId);
        return userService.getUserByUserId(userId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("User not found for userId={}", userId);
                    return ResponseEntity.notFound().build();
                });
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<User> getUserByName(@PathVariable String name) {
        log.info("Fetching user by name='{}'", name);
        return userService.getUserByName(name)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("User not found for name='{}'", name);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        String name = user.getName() != null ? user.getName().trim() : "";
        log.info("Creating user with name='{}'", name);

        if (name.isEmpty()) return ResponseEntity.badRequest().body("{\"error\":\"Username is required\"}");
        if (name.length() > 16) return ResponseEntity.badRequest().body("{\"error\":\"Username must be 16 characters or less\"}");
        if (userService.userExists(name)) {
            log.warn("User already exists: '{}'", name);
            return ResponseEntity.status(409).body("{\"error\":\"Username '" + name + "' already exists\"}");
        }

        user.setName(name);
        User savedUser = userService.createUser(user);
        return savedUser.getId() == null
                ? ResponseEntity.internalServerError().body("{\"error\":\"User not saved\"}")
                : ResponseEntity.status(201).body(savedUser);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addUserByQuery(@RequestParam String name, @RequestParam(required = false) String userId) {
        name = name.trim();
        log.info("Creating user via query params: name='{}', userId='{}'", name, userId);

        if (name.isEmpty()) return ResponseEntity.badRequest().body("{\"error\":\"Username is required\"}");
        if (name.length() > 16) return ResponseEntity.badRequest().body("{\"error\":\"Username must be 16 characters or less\"}");
        if (userService.userExists(name)) {
            log.warn("User already exists: '{}'", name);
            return ResponseEntity.status(409).body("{\"error\":\"Username '" + name + "' already exists\"}");
        }

        User user = new User();
        user.setName(name);
        user.setUserId(userId);
        User savedUser = userService.createUser(user);
        return savedUser.getId() == null
                ? ResponseEntity.internalServerError().body("{\"error\":\"User not saved\"}")
                : ResponseEntity.status(201).body(savedUser);
    }

    @PutMapping("/edit")
    public ResponseEntity<User> updateUserViaParams(@RequestParam String name, @RequestParam String userId) {
        log.info("Updating userId of '{}' to '{}'", name, userId);
        User user = userService.getByNameOrThrow(name);
        user.setUserId(userId);
        return ResponseEntity.ok(userService.updateUser(user));
    }

    @PutMapping
    public User updateUser(@RequestBody User user) {
        log.info("Updating user: {}", user.getName());
        return userService.updateUser(user);
    }

    @PutMapping("/rename")
    public ResponseEntity<?> renameUser(@RequestParam String oldName, @RequestParam String newName) {
        log.info("Renaming user '{}' to '{}'", oldName, newName);

        if (newName == null || newName.trim().isEmpty())
            return ResponseEntity.badRequest().body("{\"error\":\"New username is required\"}");

        if (newName.length() > 16)
            return ResponseEntity.badRequest().body("{\"error\":\"Username must be 16 characters or less\"}");

        if (userService.userExists(newName)) {
            log.warn("Username '{}' already exists, rename failed", newName);
            return ResponseEntity.status(409).body("{\"error\":\"Username '" + newName + "' already exists\"}");
        }

        return userService.getUserByName(oldName).map(user -> {
            String previousName = user.getName();
            user.setName(newName.trim());
            userService.updateUser(user);
            binderService.renameBinderOwner(previousName, newName.trim());
            return ResponseEntity.ok("{\"message\":\"Username updated successfully\"}");
        }).orElseGet(() -> {
            log.warn("Rename failed, user '{}' not found", oldName);
            return ResponseEntity.status(404).body("{\"error\":\"User '" + oldName + "' not found\"}");
        });
    }

    @DeleteMapping("/userid/{userId}")
    public ResponseEntity<?> deleteUserByUserId(@PathVariable String userId) {
        log.info("Deleting user by userId='{}'", userId);
        if (userService.getUserByUserId(userId).isEmpty()) {
            return ResponseEntity.status(404).body("{\"error\": \"User with userId '" + userId + "' not found\"}");
        }
        userService.deleteByUserId(userId);
        return ResponseEntity.ok("{\"message\": \"User with userId '" + userId + "' deleted successfully\"}");
    }

    @DeleteMapping("/name/{name}")
    public ResponseEntity<?> deleteUserByName(@PathVariable String name) {
        log.info("Deleting user by name='{}'", name);
        if (userService.getUserByName(name).isEmpty()) {
            return ResponseEntity.status(404).body("{\"error\": \"User with name '" + name + "' not found\"}");
        }
        userService.deleteByName(name);
        return ResponseEntity.ok("{\"message\": \"User with name '" + name + "' deleted successfully\"}");
    }
}
