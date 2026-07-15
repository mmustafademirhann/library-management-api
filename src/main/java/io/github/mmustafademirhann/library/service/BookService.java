package io.github.mmustafademirhann.library.service;

import io.github.mmustafademirhann.library.dto.BookRequest;
import io.github.mmustafademirhann.library.dto.BookResponse;
import io.github.mmustafademirhann.library.exception
    .DuplicateResourceException;
import io.github.mmustafademirhann.library.exception
    .NotFoundException;
import io.github.mmustafademirhann.library.model.Book;
import io.github.mmustafademirhann.library.repository
    .BookRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    @Transactional(readOnly = true)
    public List<BookResponse> list() {
        return bookRepository.findAll().stream()
            .map(BookResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public BookResponse get(Long id) {
        return BookResponse.from(findById(id));
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new DuplicateResourceException(
                "ISBN already registered: " + request.isbn());
        }
        Book book = Book.builder()
            .title(request.title())
            .author(request.author())
            .isbn(request.isbn())
            .totalCopies(request.totalCopies())
            .availableCopies(request.totalCopies())
            .build();
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        bookRepository.delete(findById(id));
    }

    Book findById(Long id) {
        return bookRepository.findById(id)
            .orElseThrow(() -> new NotFoundException(
                "Book not found: " + id));
    }
}
