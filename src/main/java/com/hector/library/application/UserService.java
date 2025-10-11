package com.hector.library.application;

import com.hector.library.controllers.reponse.UserResponse;
import com.hector.library.controllers.request.UserRequest;
import com.hector.library.domain.entity.Book;
import com.hector.library.domain.entity.Favorites;
import com.hector.library.domain.entity.User;
import com.hector.library.domain.repository.BookRepository;
import com.hector.library.domain.repository.FavoritesRepository;
import com.hector.library.domain.repository.UserRepository;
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

        favoritesRepository.save(favorites);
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

    private UserResponse maptoUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getNombre())
                .email(user.getEmail())
                .build();
    }


}

