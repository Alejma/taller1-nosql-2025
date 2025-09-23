package com.hector.library.application;

import com.hector.library.domain.entity.Genre;
import com.hector.library.domain.repository.GenreRepository;
import com.hector.library.exception.GenreNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository genreRepository;

    @Transactional
    public Genre updateGenreDescription(String name, String description) {
        Genre genre = genreRepository.findByName(name)
                .orElseThrow(() -> new GenreNotFoundException("Género no encontrado: " + name));
        
        genre.setDescription(description);
        return genreRepository.save(genre);
    }
}
