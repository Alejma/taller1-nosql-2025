package com.hector.library.application;

import com.hector.library.controllers.reponse.BookResponse;
import com.hector.library.controllers.request.BookRequest;
import com.hector.library.domain.entity.Author;
import com.hector.library.domain.entity.Book;
import com.hector.library.domain.repository.AuthorRepository;
import com.hector.library.domain.repository.BookRepository;
import com.hector.library.exception.BookAlreadyExistsException;
import com.hector.library.exception.BookNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final MongoTemplate mongoTemplate;

    @Transactional
    public BookResponse createBook(BookRequest request) {
        // Verificar si ya existe un libro con el mismo ISBN
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BookAlreadyExistsException("Ya existe un libro con el ISBN: " + request.getIsbn());
        }

        // Mapear BookRequest a la entidad Book
        Book book = Book.builder()
                .title(request.getTitle())
                .synopsis(request.getSynopsis())
                .genres(request.getGenres())
                .isbn(request.getIsbn())
                .author(request.getAuthor())
                .publisher(request.getPublisher())
                .publicationDate(request.getPublicationDate())
                .pageCount(request.getPageCount())
                .language(request.getLanguage())
                .coverImageUrl(request.getCoverImageUrl())
                .averageRating(request.getAverageRating())
                .ratingsCount(request.getRatingsCount())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Guardar el libro
        Book savedBook = bookRepository.save(book);
        log.info("Libro creado con ID: {}", savedBook.getId());

        // Crear o actualizar el autor con el libro nuevo
        updateAuthorWithNewBook(savedBook);

        // Convertir a DTO y retornar
        return mapToBookResponse(savedBook);
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getBooks() {
        return bookRepository.findAll()
                .stream()
                .map(this::mapToBookResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BookResponse getBookById(String id) {
        return bookRepository.findById(id)
                .map(this::mapToBookResponse)
                .orElseThrow(() -> new BookNotFoundException("Libro no encontrado con ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> searchBooks(String query) {
        // Búsqueda por título, autor o género
        Query searchQuery = new Query();
        Criteria criteria = new Criteria().orOperator(
                Criteria.where("title").regex(query, "i"),
                Criteria.where("author").regex(query, "i"),
                Criteria.where("genres").in(query)
        );
        searchQuery.addCriteria(criteria);

        return mongoTemplate.find(searchQuery, Book.class)
                .stream()
                .map(this::mapToBookResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteBook(String id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException("No se puede eliminar. Libro no encontrado con ID: " + id);
        }
        bookRepository.deleteById(id);
        log.info("Libro eliminado con ID: {}", id);
    }

    @Transactional
    public BookResponse updateBook(String id, BookRequest request) {
        return bookRepository.findById(id)
                .map(book -> {
                    // Guardar el nombre del autor original
                    String originalAuthorName = book.getAuthor();
                    // Actualizar campos
                    book.setTitle(request.getTitle());
                    book.setSynopsis(request.getSynopsis());
                    book.setGenres(request.getGenres());
                    book.setAuthor(request.getAuthor());
                    book.setPublisher(request.getPublisher());
                    book.setPublicationDate(request.getPublicationDate());
                    book.setPageCount(request.getPageCount());
                    book.setLanguage(request.getLanguage());
                    book.setCoverImageUrl(request.getCoverImageUrl());
                    book.setUpdatedAt(LocalDateTime.now());

                    // Verificar si el ISBN ha cambiado y si ya existe
                    if (!book.getIsbn().equals(request.getIsbn()) && 
                        bookRepository.existsByIsbn(request.getIsbn())) {
                        throw new BookAlreadyExistsException("Ya existe un libro con el ISBN: " + request.getIsbn());
                    }
                    book.setIsbn(request.getIsbn());

                    // Guardar el libro actualizado
                    Book updatedBook = bookRepository.save(book);
                    log.info("Libro actualizado con ID: {}", id);

                    // Actualizar la colección de autores si el autor ha cambiado
                    updateAuthorOnBookUpdate(originalAuthorName, updatedBook);

                    return mapToBookResponse(updatedBook);
                })
                .orElseThrow(() -> new BookNotFoundException("No se puede actualizar. Libro no encontrado con ID: " + id));
    }

    private void updateAuthorWithNewBook(Book book) {
        Author author = authorRepository.findByName(book.getAuthor())
                .orElseGet(() -> Author.builder().name(book.getAuthor()).build());

        Author.BookSummary summary = Author.BookSummary.builder()
                .bookId(book.getId())
                .title(book.getTitle())
                .coverImageUrl(book.getCoverImageUrl())
                .build();

        // Evitar duplicados si el libro ya está en la lista
        author.getBooks().removeIf(bookSummary -> bookSummary.getBookId().equals(book.getId()));
        author.getBooks().add(summary);

        authorRepository.save(author);
        log.info("Autor '{}' actualizado con el libro '{}'", author.getName(), book.getTitle());
    }

    private void updateAuthorOnBookUpdate(String originalAuthorName, Book updatedBook) {
        String newAuthorName = updatedBook.getAuthor();

        // Si el nombre del autor no ha cambiado, no se hace nada
        if (originalAuthorName.equals(newAuthorName)) {
            return;
        }

        // Eliminar el libro del autor original
        authorRepository.findByName(originalAuthorName).ifPresent(author -> {
            author.getBooks().removeIf(summary -> summary.getBookId().equals(updatedBook.getId()));
            authorRepository.save(author);
            log.info("Libro '{}' eliminado del autor '{}'", updatedBook.getTitle(), originalAuthorName);
        });

        // Agregar el libro al nuevo autor
        updateAuthorWithNewBook(updatedBook);
    }

    private BookResponse mapToBookResponse(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .synopsis(book.getSynopsis())
                .genres(book.getGenres())
                .isbn(book.getIsbn())
                .author(book.getAuthor())
                .publisher(book.getPublisher())
                .publicationDate(book.getPublicationDate())
                .pageCount(book.getPageCount())
                .language(book.getLanguage())
                .coverImageUrl(book.getCoverImageUrl())
                .averageRating(book.getAverageRating())
                .ratingsCount(book.getRatingsCount())
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .build();
    }
}
