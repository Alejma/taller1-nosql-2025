package com.hector.library.domain.projection;

import java.time.LocalDate;

public interface BookSnapshotProjection {
    String getId();
    String getTitle();
    String getSynopsis();
    String getIsbn();
    String getAuthor();
    String getPublisher();
    LocalDate getPublicationDate();
}
