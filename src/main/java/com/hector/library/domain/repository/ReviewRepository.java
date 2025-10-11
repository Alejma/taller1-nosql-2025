package com.hector.library.domain.repository;

import com.hector.library.domain.entity.Review;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Aggregation;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends MongoRepository<Review, String> {
    List<Review> findByBookId(String bookId);
    List<Review> findByUserId(String userId);
    @Aggregation(pipeline = {
        "{ '$match': { 'bookId': ?0 } }",
        "{ '$group': { '_id': '$bookId', 'average': { '$avg': '$rating' } } }"
    })
    Optional<Double> calculateAverageRating(String bookId);
    long countByBookId(String bookId);
}

