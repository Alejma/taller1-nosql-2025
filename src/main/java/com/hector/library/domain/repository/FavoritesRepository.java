package com.hector.library.domain.repository;

import com.hector.library.domain.entity.Favorites;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface FavoritesRepository extends MongoRepository<Favorites, String> {


    Optional<Favorites> findByUserId(String userId);
    // void deletByUserIdAndBookId(String userId, String bookId);
    boolean existsByUserIdAndLibrosBookId(String userId, String bookId);
}
