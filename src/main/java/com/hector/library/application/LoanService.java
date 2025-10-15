package com.hector.library.application;

import com.hector.library.domain.entity.Book;
import com.hector.library.domain.entity.Loan;
import com.hector.library.domain.entity.User;
import com.hector.library.domain.repository.BookRepository;
import com.hector.library.domain.repository.LoanRepository;
import com.hector.library.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanService {
    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public Loan registerLoan(String userId, String bookId) {
        Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> new IllegalArgumentException("Book not found"));
        if (book.getStatus() != Book.BookStatus.AVAILABLE) {
            throw new IllegalStateException("Book is not available for loan. Current status: " + book.getStatus());
        }
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        LocalDateTime now = LocalDateTime.now();
        Loan loan = Loan.builder()
                .bookId(bookId)
                .userId(userId)
                .loanDate(now)
                .expectedReturnDate(now.plusDays(14))
                .status(Loan.LoanStatus.ACTIVE)
                .bookTitle(book.getTitle())
                .userName(user.getNombre())
                .build();
        
        // Guardar el préstamo
        Loan savedLoan = loanRepository.save(loan);
        
        // Actualizar el estado del libro
        book.setStatus(Book.BookStatus.LOANED);
        book.setCurrentLoanId(savedLoan.getId());
        book.setLastLoanDate(now);
        bookRepository.save(book);
        
        // ACTUALIZAR EL USUARIO con el nuevo préstamo (desnormalización)
        updateUserWithNewLoan(user, bookId, book.getTitle(), now);
        
        return savedLoan;
    }

    public Loan registerReturn(String loanId) {
        Loan loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new IllegalArgumentException("Loan not found"));
        if (loan.getStatus() != Loan.LoanStatus.ACTIVE) {
            throw new IllegalStateException("Loan is not active");
        }
        Book book = bookRepository.findById(loan.getBookId())
            .orElseThrow(() -> new IllegalArgumentException("Book not found"));
        
        LocalDateTime now = LocalDateTime.now();
        loan.setActualReturnDate(now);
        loan.setStatus(Loan.LoanStatus.RETURNED);
        
        // Actualizar el estado del libro
        book.setStatus(Book.BookStatus.AVAILABLE);
        book.setCurrentLoanId(null);
        book.setLastReturnDate(now);
        bookRepository.save(book);
        
        // ACTUALIZAR EL USUARIO removiendo el préstamo de la lista (desnormalización)
        updateUserWithReturnedLoan(loan.getUserId(), loan.getBookId());
        
        return loanRepository.save(loan);
    }

    public List<Loan> findLoansByUser(String userId) {
        return loanRepository.findByUserId(userId);
    }

    public List<Loan> findLoansByStatus(Loan.LoanStatus status) {
        return loanRepository.findByStatus(status);
    }

    public List<Loan> findOverdueLoans() {
        return loanRepository.findOverdueLoans(LocalDateTime.now());
    }

    public List<Loan> findAllLoans() {
        return loanRepository.findAll();
    }
    
    /**
     * Actualiza el usuario agregando un nuevo préstamo a su lista de últimos préstamos
     * Mantiene la desnormalización para consultas eficientes
     */
    private void updateUserWithNewLoan(User user, String bookId, String bookTitle, LocalDateTime loanDate) {
        // Inicializar listas si son null
        if (user.getUltimosPrestamos() == null) {
            user.setUltimosPrestamos(new java.util.ArrayList<>());
        }
        if (user.getActividadReciente() == null) {
            user.setActividadReciente(new java.util.ArrayList<>());
        }
        if (user.getGenerosFavoritos() == null) {
            user.setGenerosFavoritos(new java.util.ArrayList<>());
        }
        if (user.getAutoresFavoritos() == null) {
            user.setAutoresFavoritos(new java.util.ArrayList<>());
        }
        
        // Obtener información del libro para datos desnormalizados
        Book book = bookRepository.findById(bookId).orElse(null);
        String autorLibro = book != null ? book.getAuthor() : "Desconocido";
        LocalDateTime fechaDevolucionEsperada = loanDate.plusDays(14);
        
        // Crear el resumen del préstamo con más información
        User.PrestamoResumen prestamoResumen = new User.PrestamoResumen(
            bookId, 
            bookTitle,
            autorLibro,
            loanDate,
            fechaDevolucionEsperada,
            "ACTIVE"
        );
        
        // Agregar al inicio de la lista (más reciente primero)
        user.getUltimosPrestamos().add(0, prestamoResumen);
        
        // Mantener solo los últimos 10 préstamos para no sobrecargar el documento
        if (user.getUltimosPrestamos().size() > 10) {
            user.getUltimosPrestamos().subList(10, user.getUltimosPrestamos().size()).clear();
        }
        
        // Actualizar estadísticas desnormalizadas
        user.setTotalPrestamos((user.getTotalPrestamos() != null ? user.getTotalPrestamos() : 0) + 1);
        user.setPrestamosActivos((user.getPrestamosActivos() != null ? user.getPrestamosActivos() : 0) + 1);
        user.setUltimoPrestamo(loanDate);
        
        // Agregar a actividad reciente
        User.ActividadReciente actividad = new User.ActividadReciente(
            "PRESTAMO",
            bookId,
            bookTitle,
            loanDate,
            "Prestó el libro: " + bookTitle
        );
        user.getActividadReciente().add(0, actividad);
        
        // Mantener solo los últimos 20 actividades
        if (user.getActividadReciente().size() > 20) {
            user.getActividadReciente().subList(20, user.getActividadReciente().size()).clear();
        }
        
        // Actualizar géneros y autores favoritos si el libro tiene esa información
        if (book != null) {
            // Agregar géneros del libro
            if (book.getGenres() != null) {
                book.getGenres().forEach(genero -> {
                    if (!user.getGenerosFavoritos().contains(genero)) {
                        user.getGenerosFavoritos().add(genero);
                    }
                });
            }
            
            // Agregar autor del libro
            if (!user.getAutoresFavoritos().contains(autorLibro)) {
                user.getAutoresFavoritos().add(autorLibro);
            }
        }
        
        // Guardar el usuario actualizado
        userRepository.save(user);
    }
    
    /**
     * Actualiza el usuario removiendo un préstamo devuelto de su lista
     * Mantiene la consistencia de datos desnormalizados
     */
    private void updateUserWithReturnedLoan(String userId, String bookId) {
        userRepository.findById(userId).ifPresent(user -> {
            LocalDateTime now = LocalDateTime.now();
            
            // Actualizar estadísticas
            if (user.getPrestamosActivos() != null && user.getPrestamosActivos() > 0) {
                user.setPrestamosActivos(user.getPrestamosActivos() - 1);
            }
            
            // Actualizar la lista de últimos préstamos
            if (user.getUltimosPrestamos() != null) {
                user.getUltimosPrestamos().removeIf(prestamo -> 
                    prestamo.getLibroId().equals(bookId)
                );
            }
            
            // Agregar a actividad reciente
            if (user.getActividadReciente() == null) {
                user.setActividadReciente(new java.util.ArrayList<>());
            }
            
            // Obtener información del libro para la actividad
            Book book = bookRepository.findById(bookId).orElse(null);
            String tituloLibro = book != null ? book.getTitle() : "Libro desconocido";
            
            User.ActividadReciente actividad = new User.ActividadReciente(
                "DEVOLUCION",
                bookId,
                tituloLibro,
                now,
                "Devolvió el libro: " + tituloLibro
            );
            user.getActividadReciente().add(0, actividad);
            
            // Mantener solo los últimos 20 actividades
            if (user.getActividadReciente().size() > 20) {
                user.getActividadReciente().subList(20, user.getActividadReciente().size()).clear();
            }
            
            userRepository.save(user);
        });
    }
}

