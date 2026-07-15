package io.github.mmustafademirhann.library.repository;

import io.github.mmustafademirhann.library.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbn(String isbn);
}
