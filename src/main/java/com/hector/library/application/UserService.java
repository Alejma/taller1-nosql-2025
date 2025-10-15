package com.hector.library.application;

import com.hector.library.controllers.reponse.UserResponse;
import com.hector.library.controllers.reponse.UserStatistics;
import com.hector.library.controllers.request.UserRequest;
import com.hector.library.domain.entity.Book;
import com.hector.library.domain.entity.Favorites;
import com.hector.library.domain.entity.User;
import com.hector.library.domain.repository.*;
import com.hector.library.exception.BookNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final FavoritesRepository favoritesRepository;
    private final BookRepository bookRepository;
    private final ReviewRepository reviewRepository;
    private final LoanRepository loanRepository;


    @Transactional(readOnly = true)
    @Cacheable(value = "users")
    public List<UserResponse> getUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::maptoUserResponse)
                .collect(Collectors.toList());
    }

    public void addToFavorites(String userId, String bookId) {
        if (favoritesRepository.existsByUserIdAndLibrosBookId(userId, bookId)) {
            throw new IllegalStateException("Book already in favorites");
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        Favorites favorites = favoritesRepository.findByUserId(userId)
                .orElse(new Favorites(null, userId, new ArrayList<>()));

        favorites.getLibros().add(new Favorites.LibroFavorito(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                LocalDateTime.now()
        ));

    Favorites saved = favoritesRepository.save(favorites);

    // Actualizar campo desnormalizado en User
    userRepository.findById(userId).ifPresent(user -> {
        List<Favorites.LibroFavorito> userFavs = user.getFavoritos();
        if (userFavs == null) {
        userFavs = new ArrayList<>();
        }
        userFavs.add(new Favorites.LibroFavorito(
            book.getId(), book.getTitle(), book.getAuthor(), LocalDateTime.now()
        ));
        user.setFavoritos(userFavs);
        userRepository.save(user);
    });

    // return saved or void as per method signature
        
    }


    public void removeFromFavorites(String userId, String bookId) {
        favoritesRepository.existsByUserIdAndLibrosBookId(userId, bookId);
    }

    public List<Favorites.LibroFavorito> getFavorites(String userId) {
        return favoritesRepository.findByUserId(userId)
                .map(Favorites::getLibros)
                .orElse(new ArrayList<>());
    }




    public UserResponse createUSer(UserRequest request) {
        User user = User.builder()
                .nombre(request.getName())
                .email(request.getEmail())
                .build();
        User savedUser = userRepository.save(user);
        return maptoUserResponse(savedUser);
    }

    public UserResponse updateUser(String id, UserRequest request) {
        return userRepository.findById(id).map(user -> {
            String oldName = user.getNombre();
            String newName = request.getName();
            user.setNombre(newName);
            user.setEmail(request.getEmail());
            User saved = userRepository.save(user);

            // Propagar cambio de nombre a reviews del usuario (user snapshot)
            java.util.List<com.hector.library.domain.entity.Review> reviews = reviewRepository.findByUserId(id);
            java.util.List<com.hector.library.domain.entity.Review> reviewsToSave = new java.util.ArrayList<>();
            java.util.Set<String> affectedBookIds = new java.util.HashSet<>();
            for (com.hector.library.domain.entity.Review r: reviews) {
                if (r.getUser() != null) {
                    r.getUser().setNombre(newName);
                    reviewsToSave.add(r);
                }
                if (r.getBookId() != null) {
                    affectedBookIds.add(r.getBookId());
                }
            }
            if (!reviewsToSave.isEmpty()) {
                reviewRepository.saveAll(reviewsToSave);
            }

            // Actualizar las entradas embebidas en los libros afectados de una sola vez
            if (!affectedBookIds.isEmpty()) {
                java.util.List<Book> books = bookRepository.findAllById(affectedBookIds);
                java.util.List<Book> booksToSave = new java.util.ArrayList<>();
                for (Book book: books) {
                    boolean changed = false;
                    if (book.getReviews() != null) {
                        for (Book.Review br: book.getReviews()) {
                            if (br.getUserId() != null && br.getUserId().equals(id) && !newName.equals(br.getUserName())) {
                                br.setUserName(newName);
                                changed = true;
                            }
                        }
                    }
                    if (changed) booksToSave.add(book);
                }
                if (!booksToSave.isEmpty()) {
                    bookRepository.saveAll(booksToSave);
                }
            }

            // Propagar cambio de nombre a prestamos (loans) en bulk
            java.util.List<com.hector.library.domain.entity.Loan> loans = loanRepository.findByUserId(id);
            if (!loans.isEmpty()) {
                loans.forEach(ln -> ln.setUserName(newName));
                loanRepository.saveAll(loans);
            }

            return maptoUserResponse(saved);
        }).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    private UserResponse maptoUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getNombre())
                .email(user.getEmail())
                .build();
    }

    /**
     * Obtiene los últimos préstamos de un usuario (datos desnormalizados)
     * @param userId ID del usuario
     * @return Lista de resúmenes de préstamos
     */
    public List<User.PrestamoResumen> getRecentLoans(String userId) {
        return userRepository.findById(userId)
                .map(User::getUltimosPrestamos)
                .orElse(new ArrayList<>());
    }
    
    /**
     * Obtiene la actividad reciente de un usuario (datos desnormalizados)
     * @param userId ID del usuario
     * @return Lista de actividades recientes
     */
    public List<User.ActividadReciente> getUserActivity(String userId) {
        return userRepository.findById(userId)
                .map(User::getActividadReciente)
                .orElse(new ArrayList<>());
    }
    
    /**
     * Obtiene las estadísticas de un usuario (datos desnormalizados)
     * @param userId ID del usuario
     * @return Estadísticas del usuario
     */
    public UserStatistics getUserStatistics(String userId) {
        return userRepository.findById(userId)
                .map(user -> UserStatistics.builder()
                        .totalPrestamos(user.getTotalPrestamos())
                        .prestamosActivos(user.getPrestamosActivos())
                        .prestamosVencidos(user.getPrestamosVencidos())
                        .ultimoPrestamo(user.getUltimoPrestamo())
                        .fechaRegistro(user.getFechaRegistro())
                        .totalActividades(user.getActividadReciente() != null ? user.getActividadReciente().size() : 0)
                        .build())
                .orElse(UserStatistics.builder().build());
    }
    
    /**
     * Obtiene los géneros favoritos de un usuario (datos desnormalizados)
     * @param userId ID del usuario
     * @return Lista de géneros favoritos
     */
    public List<String> getFavoriteGenres(String userId) {
        return userRepository.findById(userId)
                .map(User::getGenerosFavoritos)
                .orElse(new ArrayList<>());
    }
    
    /**
     * Obtiene los autores favoritos de un usuario (datos desnormalizados)
     * @param userId ID del usuario
     * @return Lista de autores favoritos
     */
    public List<String> getFavoriteAuthors(String userId) {
        return userRepository.findById(userId)
                .map(User::getAutoresFavoritos)
                .orElse(new ArrayList<>());
    }

}

