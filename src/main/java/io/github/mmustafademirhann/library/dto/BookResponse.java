package io.github.mmustafademirhann.library.dto;

import io.github.mmustafademirhann.library.model.Book;

public record BookResponse(
    Long id,
    String title,
    String author,
    String isbn,
    int totalCopies,
    int availableCopies
) {

    public static BookResponse from(Book book) {
        return new BookResponse(
            book.getId(),
            book.getTitle(),
            book.getAuthor(),
            book.getIsbn(),
            book.getTotalCopies(),
            book.getAvailableCopies());
    }
}
