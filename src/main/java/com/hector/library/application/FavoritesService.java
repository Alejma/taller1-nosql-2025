package com.hector.library.application;

import com.hector.library.domain.entity.Book;
import com.hector.library.domain.entity.Favorites;
import com.hector.library.domain.entity.User;
import com.hector.library.domain.repository.BookRepository;
import com.hector.library.domain.repository.FavoritesRepository;
import com.hector.library.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoritesService {


    private final FavoritesRepository favoritesRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    // Obtener favoritos por usuario
    public Favorites getFavoritesByUserId(String userId) {
        return favoritesRepository.findByUserId(userId)
                .orElse(new Favorites(null, userId, new ArrayList<>()));
    }

    // Agregar libro a favoritos
    public Favorites addToFavorites(String userId, String bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (favoritesRepository.existsByUserIdAndLibrosBookId(userId, bookId)) {
            throw new IllegalStateException("El libro ya está en favoritos");
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Libro no encontrado"));

        Favorites favorites = getFavoritesByUserId(userId);

        Favorites.LibroFavorito favoriteBook = new Favorites.LibroFavorito(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                LocalDateTime.now()
        );

        favorites.getLibros().add(favoriteBook);
        Favorites saved = favoritesRepository.save(favorites);

        // Mantener el campo desnormalizado en el documento User
        user.getFavoritos(); // ensure getter available
        List<Favorites.LibroFavorito> userFavs = user.getFavoritos();
        if (userFavs == null) {
            userFavs = new ArrayList<>();
        }
        userFavs.add(favoriteBook);
        user.setFavoritos(userFavs);
        userRepository.save(user);

        return saved;
    }

    // Eliminar libro de favoritos
/*
    public void removeFromFavorites(String userId, String bookId) {
        Favorites favorites = getFavoritesByUserId(userId);
        favorites.getLibros().removeIf(book -> book.getBookId().equals(bookId));
        favoritesRepository.save(favorites);
    }
*/

    // Obtener todos los libros favoritos del usuario
    public List<Favorites.LibroFavorito> getAllFavoriteBooks(String userId) {
        return getFavoritesByUserId(userId).getLibros();
    }

    // Verificar si un libro está en favoritos
    public boolean isBookInFavorites(String userId, String bookId) {
        return favoritesRepository.existsByUserIdAndLibrosBookId(userId, bookId);
    }

}


