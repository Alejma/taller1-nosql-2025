package com.hector.library.application;

import com.hector.library.domain.entity.Book;
import com.hector.library.domain.entity.Review;
import com.hector.library.domain.entity.User;
import com.hector.library.domain.repository.BookRepository;
import com.hector.library.domain.repository.ReviewRepository;
import com.hector.library.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public Review createReview(String userId, String bookId, int rating, String comment) {
        User u = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Book b = bookRepository.findById(bookId)
            .orElseThrow(() -> new IllegalArgumentException("Book not found"));

        var prestamos = (u.getUltimosPrestamos() == null) ? java.util.List.<Review.PrestamoResumenSnapshot>of()
                : u.getUltimosPrestamos().stream()
                .map(p -> Review.PrestamoResumenSnapshot.builder()
                        .libroId(p.getLibroId())
                        .tituloLibro(p.getTituloLibro())
                        .fechaPrestamo(p.getFechaPrestamo())
                        .build())
                .toList();

        var userSnap = Review.UserSnapshot.builder()
                .id(u.getId())
                .nombre(u.getNombre())
                .email(u.getEmail())
                .fechaRegistro(u.getFechaRegistro())
                .ultimosPrestamos(prestamos)
                .build();

        var bookSnap = Review.BookSnapshot.builder()
                .id(b.getId())
                .title(b.getTitle())
                .synopsis(b.getSynopsis())
                .isbn(b.getIsbn())
                .author(b.getAuthor())
                .publisher(b.getPublisher())
                .publicationDate(b.getPublicationDate())
                .build();

        Review review = Review.builder()
                .bookId(bookId)
                .userId(userId)
                .rating(rating)
                .comment(comment)
                .createdAt(LocalDateTime.now())
                .user(userSnap)
                .book(bookSnap)
                .build();
        Review saved = reviewRepository.save(review);
        // Añadir reseña desnormalizada en el documento Book
        bookRepository.findById(bookId).ifPresent(book -> {
            java.util.List<Book.Review> bookReviews = book.getReviews();
            if (bookReviews == null) {
                bookReviews = new java.util.ArrayList<>();
            }
            Book.Review r = new Book.Review();
            r.setUserId(u.getId());
            r.setUserName(u.getNombre());
            r.setRating(rating);
            r.setComment(comment);
            r.setReviewDate(saved.getCreatedAt());
            bookReviews.add(r);
            book.setReviews(bookReviews);
            bookRepository.save(book);
        });

        // Añadir resumen de reseña desnormalizado en el documento User
        userRepository.findById(userId).ifPresent(user -> {
            java.util.List<User.ReviewSummary> userReviews = user.getReseñas();
            if (userReviews == null) {
                userReviews = new java.util.ArrayList<>();
            }
            User.ReviewSummary s = new User.ReviewSummary(
                    bookId,
                    b.getTitle(),
                    rating,
                    comment,
                    saved.getCreatedAt()
            );
            userReviews.add(s);
            user.setReseñas(userReviews);
            userRepository.save(user);
        });

        updateBookReviewStats(bookId);
        return saved;
    }

    public List<Review> getReviewsByBook(String bookId) {
        return reviewRepository.findByBookId(bookId);
    }

    public List<Review> getReviewsByUser(String userId) {
        return reviewRepository.findByUserId(userId);
    }

    public List<Review> findAllReviews() {
        return reviewRepository.findAll();
    }

    public Double getAverageRating(String bookId) {
        return reviewRepository.calculateAverageRating(bookId).orElse(0.0);
    }

    private void updateBookReviewStats(String bookId) {
        Double avg = reviewRepository.calculateAverageRating(bookId).orElse(0.0);
        long count = reviewRepository.countByBookId(bookId);
        bookRepository.findById(bookId).ifPresent(book -> {
            book.setAverageRating(avg);
            book.setReviewCount((int) count);
            bookRepository.save(book);
        });
    }
}

