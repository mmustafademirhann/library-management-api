package io.github.mmustafademirhann.library.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record BookRequest(

    @NotBlank(message = "title is required")
    String title,

    @NotBlank(message = "author is required")
    String author,

    @NotBlank(message = "isbn is required")
    @Pattern(regexp = "[0-9-]{10,17}",
        message = "isbn must be 10-17 digits/dashes")
    String isbn,

    @Min(value = 1, message = "totalCopies must be at least 1")
    int totalCopies
) {
}
