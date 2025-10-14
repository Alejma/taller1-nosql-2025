package com.hector.library.domain.repository;

import com.hector.library.domain.entity.User;
import com.hector.library.domain.projection.UserSnapshotProjection;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    /**
     * Busca un usuario por su email.
     * @param email Email del usuario a buscar.
     * @return Un Optional que contiene al usuario si se encuentra.
     */
    Optional<User> findByEmail(String email);
    List<User> findByNombreContainingIgnoreCase(String nombre);

    /**
     * Busca usuarios que hayan prestado un libro específico.
     * @param libroId ID del libro prestado.
     * @return Lista de usuarios que han prestado el libro.
     */
    @Query("{'ultimosPrestamos': {$elemMatch: {'libroId': ?0}}}")
    List<User> findByLibroIdInUltimosPrestamos(String libroId);

    Optional<UserSnapshotProjection> findProjectedById(String id);
}
