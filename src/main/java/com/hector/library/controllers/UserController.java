package com.hector.library.controllers;

import com.hector.library.application.UserService;
import com.hector.library.controllers.reponse.UserResponse;
import com.hector.library.controllers.reponse.UserStatistics;
import com.hector.library.controllers.request.UserRequest;
import com.hector.library.domain.entity.User;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "API para la gestión de Users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping

    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest userRequest) {
        UserResponse response = userService.createUSer(userRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

/*    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable String id) {
        return userService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }*/

/*    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable String id, @RequestBody User user) {
        return ResponseEntity.ok(userService.update(id, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }*/

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getUsers());
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable String id, @Valid @RequestBody UserRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @GetMapping("/{id}/recent-loans")
    public ResponseEntity<List<User.PrestamoResumen>> getRecentLoans(@PathVariable String id) {
        return ResponseEntity.ok(userService.getRecentLoans(id));
    }
    
    @GetMapping("/{id}/activity")
    public ResponseEntity<List<User.ActividadReciente>> getUserActivity(@PathVariable String id) {
        return ResponseEntity.ok(userService.getUserActivity(id));
    }
    
    @GetMapping("/{id}/statistics")
    public ResponseEntity<UserStatistics> getUserStatistics(@PathVariable String id) {
        return ResponseEntity.ok(userService.getUserStatistics(id));
    }
    
    @GetMapping("/{id}/favorite-genres")
    public ResponseEntity<List<String>> getFavoriteGenres(@PathVariable String id) {
        return ResponseEntity.ok(userService.getFavoriteGenres(id));
    }
    
    @GetMapping("/{id}/favorite-authors")
    public ResponseEntity<List<String>> getFavoriteAuthors(@PathVariable String id) {
        return ResponseEntity.ok(userService.getFavoriteAuthors(id));
    }
}

