package com.hector.library.controllers;

import com.hector.library.application.FavoritesService;
import com.hector.library.domain.entity.Favorites;
import com.hector.library.domain.entity.Favorites.LibroFavorito;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/favorites")
@Tag(name = "Favorites", description = "API para la gestión de Favorites")
@RequiredArgsConstructor
public class FavoritesController {
    private final FavoritesService favoritesService;

    @GetMapping("/{userId}")
    public ResponseEntity<List<LibroFavorito>> getFavorites(@PathVariable String userId) {
        return ResponseEntity.ok(favoritesService.getAllFavoriteBooks(userId));
    }

    @PostMapping("/{userId}/{bookId}")
    public ResponseEntity<Favorites> addToFavorites(@PathVariable String userId, @PathVariable String bookId) {
        return ResponseEntity.ok(favoritesService.addToFavorites(userId, bookId));
    }

/*    @DeleteMapping("/{userId}/{bookId}")
    public ResponseEntity<Void> removeFromFavorites(@PathVariable String userId, @PathVariable String bookId) {
        favoritesService.removeFromFavorites(userId, bookId);
        return ResponseEntity.noContent().build();
    }*/

    @GetMapping("/{userId}/contains/{bookId}")
    public ResponseEntity<Boolean> isBookInFavorites(@PathVariable String userId, @PathVariable String bookId) {
        return ResponseEntity.ok(favoritesService.isBookInFavorites(userId, bookId));
    }
}
