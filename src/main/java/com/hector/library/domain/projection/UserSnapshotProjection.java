package com.hector.library.domain.projection;

import com.hector.library.domain.entity.User;
import java.time.LocalDateTime;
import java.util.List;

public interface UserSnapshotProjection {
    String getId();
    String getNombre();
    String getEmail();
    LocalDateTime getFechaRegistro();
    List<User.PrestamoResumen> getUltimosPrestamos();
}
