package com.hector.library.controllers;

import com.hector.library.application.BookService;
import com.hector.library.controllers.reponse.BookResponse;
import com.hector.library.controllers.request.BookRequest;
import com.hector.library.domain.entity.Book;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/books")
@Tag(name = "Libros", description = "API para la gestión de libros")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @PostMapping
    @Operation(summary = "Crear un nuevo libro")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Libro creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "409", description = "Ya existe un libro con el mismo ISBN")
    })
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookRequest bookRequest) {
        BookResponse response = bookService.createBook(bookRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Obtener todos los libros")
    @ApiResponse(responseCode = "200", description = "Lista de libros obtenida exitosamente")
    public ResponseEntity<List<BookResponse>> getAllBooks() {
        return ResponseEntity.ok(bookService.getBooks());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un libro por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Libro encontrado"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado")
    })
    public ResponseEntity<BookResponse> getBookById(@PathVariable String id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Buscar libros por término de búsqueda")
    @ApiResponse(responseCode = "200", description = "Búsqueda completada")
    public ResponseEntity<List<BookResponse>> searchBooks(@RequestParam String query) {
        return ResponseEntity.ok(bookService.searchBooks(query));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un libro existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Libro actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado"),
        @ApiResponse(responseCode = "409", description = "El ISBN ya está en uso por otro libro")
    })
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable String id,
            @Valid @RequestBody BookRequest bookRequest) {
        return ResponseEntity.ok(bookService.updateBook(id, bookRequest));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un libro")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Libro eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado")
    })
    public void deleteBook(@PathVariable String id) {
        bookService.deleteBook(id);
    }

    @GetMapping("/available")
    @Operation(summary = "Obtener libros disponibles")
    @ApiResponse(responseCode = "200", description = "Lista de libros disponibles obtenida exitosamente")
    public ResponseEntity<List<BookResponse>> getAvailableBooks() {
        return ResponseEntity.ok(bookService.getAvailableBooks());
    }

    @GetMapping("/loaned")
    @Operation(summary = "Obtener libros prestados")
    @ApiResponse(responseCode = "200", description = "Lista de libros prestados obtenida exitosamente")
    public ResponseEntity<List<BookResponse>> getLoanedBooks() {
        return ResponseEntity.ok(bookService.getLoanedBooks());
    }

    @GetMapping("/popular")
    @Operation(summary = "Obtener libros populares")
    @ApiResponse(responseCode = "200", description = "Lista de libros populares obtenida exitosamente")
    public ResponseEntity<List<BookResponse>> getPopularBooks(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(bookService.getPopularBooks(limit));
    }

    @GetMapping("/top-rated")
    @Operation(summary = "Obtener libros mejor calificados")
    @ApiResponse(responseCode = "200", description = "Lista de libros mejor calificados obtenida exitosamente")
    public ResponseEntity<List<BookResponse>> getTopRatedBooks(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(bookService.getTopRatedBooks(limit));
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "Obtener libros por estado")
    @ApiResponse(responseCode = "200", description = "Lista de libros por estado obtenida exitosamente")
    public ResponseEntity<List<BookResponse>> getBooksByStatus(@PathVariable Book.BookStatus status) {
        return ResponseEntity.ok(bookService.getBooksByStatus(status));
    }
    
    @GetMapping("/maintenance")
    @Operation(summary = "Obtener libros en mantenimiento")
    @ApiResponse(responseCode = "200", description = "Lista de libros en mantenimiento obtenida exitosamente")
    public ResponseEntity<List<BookResponse>> getMaintenanceBooks() {
        return ResponseEntity.ok(bookService.getBooksByStatus(Book.BookStatus.MAINTENANCE));
    }
    
    @GetMapping("/lost")
    @Operation(summary = "Obtener libros perdidos")
    @ApiResponse(responseCode = "200", description = "Lista de libros perdidos obtenida exitosamente")
    public ResponseEntity<List<BookResponse>> getLostBooks() {
        return ResponseEntity.ok(bookService.getBooksByStatus(Book.BookStatus.LOST));
    }
    
    @GetMapping("/damaged")
    @Operation(summary = "Obtener libros dañados")
    @ApiResponse(responseCode = "200", description = "Lista de libros dañados obtenida exitosamente")
    public ResponseEntity<List<BookResponse>> getDamagedBooks() {
        return ResponseEntity.ok(bookService.getBooksByStatus(Book.BookStatus.DAMAGED));
    }
    
    @PutMapping("/{id}/status")
    @Operation(summary = "Cambiar estado de un libro")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estado del libro cambiado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado")
    })
    public ResponseEntity<BookResponse> changeBookStatus(
            @PathVariable String id,
            @RequestParam Book.BookStatus status) {
        return ResponseEntity.ok(bookService.changeBookStatus(id, status));
    }
}
